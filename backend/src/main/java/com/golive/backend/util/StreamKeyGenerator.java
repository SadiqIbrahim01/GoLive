package com.golive.backend.util;

import java.security.SecureRandom;

public class StreamKeyGenerator {

    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int KEY_LENGTH = 24;
    private static final SecureRandom random = new SecureRandom();

    public static String generateStreamKey() {
        StringBuilder key = new StringBuilder("live_");

        for (int i = 0; i < KEY_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            key.append(CHARACTERS.charAt(index));
        }

        return key.toString();
    }
}