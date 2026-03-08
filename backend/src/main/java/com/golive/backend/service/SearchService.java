package com.golive.backend.service;

import com.golive.backend.domain.stream.Stream;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.search.SearchRequest;
import com.golive.backend.dto.search.SearchResponse;
import com.golive.backend.dto.response.StreamResponse;
import com.golive.backend.dto.response.UserResponse;
import com.golive.backend.repository.StreamRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final StreamRepository streamRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public SearchResponse search(SearchRequest request) {
        long startTime = System.currentTimeMillis();

        // Validate and sanitize input
        String query = sanitizeQuery(request.getQuery());
        if (query == null || query.trim().isEmpty()) {
            return buildEmptyResponse(request, startTime);
        }

        String type = request.getType() != null ? request.getType().toLowerCase() : "all";
        int page = request.getPage() != null && request.getPage() >= 0 ? request.getPage() : 0;
        int size = request.getSize() != null && request.getSize() > 0 ? Math.min(request.getSize(), 100) : 20;

        SearchResponse response = SearchResponse.builder()
                .query(query)
                .type(type)
                .page(page)
                .size(size)
                .build();

        // Search based on type
        switch (type) {
            case "streams":
                searchStreams(query, request, page, size, response);
                break;
            case "users":
                searchUsers(query, page, size, response);
                break;
            case "all":
            default:
                searchAll(query, request, page, size, response);
                break;
        }

        long endTime = System.currentTimeMillis();
        response.setSearchTimeMs(endTime - startTime);

        log.info("Search completed: query='{}', type='{}', results={}, time={}ms",
                query, type, response.getTotalResults(), response.getSearchTimeMs());

        return response;
    }

    private void searchAll(String query, SearchRequest request, int page, int size, SearchResponse response) {
        // Search streams and users with smaller page size each
        int halfSize = size / 2;

        Pageable streamPageable = PageRequest.of(0, halfSize);
        Pageable userPageable = PageRequest.of(0, halfSize);

        // Search streams
        Page<Stream> streamPage;
        if (request.getIsLive() != null && request.getIsLive()) {
            streamPage = streamRepository.searchLiveStreams(query, streamPageable);
        } else if (request.getCategory() != null) {
            try {
                Long categoryId = Long.parseLong(request.getCategory());
                streamPage = streamRepository.searchStreamsByCategory(query, categoryId, streamPageable);
            } catch (NumberFormatException e) {
                streamPage = streamRepository.searchStreams(query, streamPageable);
            }
        } else {
            streamPage = streamRepository.searchStreams(query, streamPageable);
        }

        // Search users
        Page<User> userPage = userRepository.searchUsers(query, userPageable);

        // Convert to DTOs
        List<StreamResponse> streams = streamPage.getContent().stream()
                .map(StreamResponse::fromStream)
                .collect(Collectors.toList());

        List<UserResponse> users = userPage.getContent().stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());

        // Get total counts
        long streamCount = streamRepository.countSearchResults(query);
        long userCount = userRepository.countSearchResults(query);

        response.setStreams(streams);
        response.setUsers(users);
        response.setStreamCount(streamCount);
        response.setUserCount(userCount);
        response.setVodCount(0L); // TODO: Implement when VODs are added
        response.setClipCount(0L); // TODO: Implement when clips are added
        response.setTotalResults(streamCount + userCount);
        response.setTotalPages(1); // All results in one page for "all" type
    }

    private void searchStreams(String query, SearchRequest request, int page, int size, SearchResponse response) {
        Pageable pageable = createPageable(page, size, request.getSortBy());

        Page<Stream> streamPage;

        // Apply filters
        if (request.getIsLive() != null && request.getIsLive()) {
            streamPage = streamRepository.searchLiveStreams(query, pageable);
        } else if (request.getCategory() != null) {
            try {
                Long categoryId = Long.parseLong(request.getCategory());
                streamPage = streamRepository.searchStreamsByCategory(query, categoryId, pageable);
            } catch (NumberFormatException e) {
                streamPage = streamRepository.searchStreams(query, pageable);
            }
        } else {
            streamPage = streamRepository.searchStreams(query, pageable);
        }

        // Convert to DTOs
        List<StreamResponse> streams = streamPage.getContent().stream()
                .map(StreamResponse::fromStream)
                .collect(Collectors.toList());

        response.setStreams(streams);
        response.setUsers(new ArrayList<>());
        response.setStreamCount((long) streamPage.getTotalElements());
        response.setUserCount(0L);
        response.setVodCount(0L);
        response.setClipCount(0L);
        response.setTotalResults((long) streamPage.getTotalElements());
        response.setTotalPages(streamPage.getTotalPages());
    }

    private void searchUsers(String query, int page, int size, SearchResponse response) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "followerCount"));

        Page<User> userPage = userRepository.searchUsers(query, pageable);

        // Convert to DTOs
        List<UserResponse> users = userPage.getContent().stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());

        response.setStreams(new ArrayList<>());
        response.setUsers(users);
        response.setStreamCount(0L);
        response.setUserCount((long) userPage.getTotalElements());
        response.setVodCount(0L);
        response.setClipCount(0L);
        response.setTotalResults((long) userPage.getTotalElements());
        response.setTotalPages(userPage.getTotalPages());
    }

    @Transactional(readOnly = true)
    public SearchResponse getSuggestions(String query, int limit) {
        long startTime = System.currentTimeMillis();

        String sanitizedQuery = sanitizeQuery(query);
        if (sanitizedQuery == null || sanitizedQuery.trim().isEmpty()) {
            return buildEmptyResponse(SearchRequest.builder().query(query).build(), startTime);
        }

        // Get top suggestions (3 streams, 3 users)
        Pageable streamPageable = PageRequest.of(0, 3);
        Pageable userPageable = PageRequest.of(0, 3);

        Page<Stream> streamPage = streamRepository.searchStreams(sanitizedQuery, streamPageable);
        Page<User> userPage = userRepository.searchUsers(sanitizedQuery, userPageable);

        List<StreamResponse> streams = streamPage.getContent().stream()
                .map(StreamResponse::fromStream)
                .collect(Collectors.toList());

        List<UserResponse> users = userPage.getContent().stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());

        long endTime = System.currentTimeMillis();

        return SearchResponse.builder()
                .query(sanitizedQuery)
                .type("suggestions")
                .streams(streams)
                .users(users)
                .streamCount((long) streams.size())
                .userCount((long) users.size())
                .totalResults((long) (streams.size() + users.size()))
                .page(0)
                .size(limit)
                .totalPages(1)
                .searchTimeMs(endTime - startTime)
                .build();
    }

    private Pageable createPageable(int page, int size, String sortBy) {
        Sort sort;

        if (sortBy != null) {
            switch (sortBy.toLowerCase()) {
                case "viewers":
                    sort = Sort.by(Sort.Direction.DESC, "viewerCount");
                    break;
                case "recent":
                    sort = Sort.by(Sort.Direction.DESC, "startedAt");
                    break;
                case "popular":
                    sort = Sort.by(Sort.Direction.DESC, "totalViews");
                    break;
                case "relevance":
                default:
                    // Default ordering is handled in the repository query
                    sort = Sort.unsorted();
                    break;
            }
        } else {
            sort = Sort.unsorted();
        }

        return PageRequest.of(page, size, sort);
    }

    private String sanitizeQuery(String query) {
        if (query == null) {
            return null;
        }

        // Trim and remove excessive whitespace
        query = query.trim().replaceAll("\\s+", " ");

        // Remove potentially harmful characters for SQL LIKE
        // Allow: letters, numbers, spaces, common punctuation
        query = query.replaceAll("[^a-zA-Z0-9\\s\\-_@.]", "");

        // Limit length
        if (query.length() > 100) {
            query = query.substring(0, 100);
        }

        return query;
    }

    private SearchResponse buildEmptyResponse(SearchRequest request, long startTime) {
        long endTime = System.currentTimeMillis();

        return SearchResponse.builder()
                .query(request.getQuery())
                .type(request.getType() != null ? request.getType() : "all")
                .streams(new ArrayList<>())
                .users(new ArrayList<>())
                .streamCount(0L)
                .userCount(0L)
                .vodCount(0L)
                .clipCount(0L)
                .totalResults(0L)
                .page(request.getPage() != null ? request.getPage() : 0)
                .size(request.getSize() != null ? request.getSize() : 20)
                .totalPages(0)
                .searchTimeMs(endTime - startTime)
                .build();
    }
}