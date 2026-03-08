package com.golive.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate Limiting Filter - Prevents API abuse by limiting requests per IP.
 *
 * Uses an in-memory sliding window counter.
 * For production, replace with Redis-backed rate limiting.
 */
@Slf4j
@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    @Value("${rate.limit.enabled:true}")
    private boolean rateLimitEnabled;

    @Value("${rate.limit.requests.per.minute:60}")
    private int requestsPerMinute;

    @Value("${rate.limit.auth.requests.per.minute:10}")
    private int authRequestsPerMinute;

    // In-memory store: IP -> {count, windowStart}
    private final Map<String, RequestWindow> requestCounts = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if (!rateLimitEnabled) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = getClientIp(request);
        String requestUri = request.getRequestURI();

        // Determine rate limit based on endpoint type
        int limit = requestsPerMinute;
        if (requestUri.contains("/api/v1/auth/")) {
            limit = authRequestsPerMinute; // Stricter limit for auth endpoints
        }

        // Check rate limit
        if (isRateLimited(clientIp, requestUri, limit)) {
            log.warn("Rate limit exceeded: ip={}, uri={}", clientIp, requestUri);

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.setHeader("Retry-After", "60");
            response.setHeader("X-RateLimit-Limit", String.valueOf(limit));
            response.setHeader("X-RateLimit-Remaining", "0");

            response.getWriter().write("""
                {
                    "error": "TOO_MANY_REQUESTS",
                    "message": "Rate limit exceeded. Please wait before making more requests.",
                    "details": null,
                    "timestamp": "%s"
                }
                """.formatted(LocalDateTime.now()));

            return;
        }

        // Add rate limit headers to response
        RequestWindow window = requestCounts.get(getKey(clientIp, requestUri));
        if (window != null) {
            int remaining = Math.max(0, limit - window.count.get());
            response.setHeader("X-RateLimit-Limit", String.valueOf(limit));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(remaining));
        }

        filterChain.doFilter(request, response);
    }

    private boolean isRateLimited(String clientIp, String uri, int limit) {
        String key = getKey(clientIp, uri);
        long now = System.currentTimeMillis();
        long windowDuration = 60_000L; // 1 minute

        requestCounts.compute(key, (k, window) -> {
            if (window == null || now - window.windowStart > windowDuration) {
                // New window
                return new RequestWindow(now);
            }
            window.count.incrementAndGet();
            return window;
        });

        RequestWindow currentWindow = requestCounts.get(key);
        return currentWindow != null && currentWindow.count.get() > limit;
    }

    private String getKey(String ip, String uri) {
        // Group by IP and endpoint category (not exact URI to avoid key explosion)
        String category = "general";
        if (uri.contains("/auth/")) category = "auth";
        else if (uri.contains("/streams/")) category = "streams";
        else if (uri.contains("/search")) category = "search";

        return ip + ":" + category;
    }

    private String getClientIp(HttpServletRequest request) {
        // Check for forwarded headers (proxy/load balancer)
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    private static class RequestWindow {
        final long windowStart;
        final AtomicInteger count;

        RequestWindow(long windowStart) {
            this.windowStart = windowStart;
            this.count = new AtomicInteger(1);
        }
    }
}