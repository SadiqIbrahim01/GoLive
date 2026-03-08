package com.golive.backend.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class StripeConfig {

    @Value("${stripe.api.key}")
    private String apiKey;

    @Value("${stripe.enabled:false}")
    private boolean stripeEnabled;

    @PostConstruct
    public void init() {
        if (stripeEnabled) {
            Stripe.apiKey = apiKey;
            log.info("✅ Stripe initialized: API key configured");
        } else {
            log.info("⚠️ Stripe disabled: Using mock payment mode");
        }
    }
}