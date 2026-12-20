package com.qa.demoqa.utils;

import java.util.UUID;

/**
 * Generates unique, isolated test data for both FE and BE test suites.
 */
public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    public static String uniqueUsername() {
        return "qa_user_" + uniqueSuffix();
    }

    /**
     * Satisfies DemoQA's password policy:
     * >= 8 chars, uppercase, lowercase, digit, and special character.
     */
    public static String validPassword() {
        return "QaPass!123";
    }

    public static String weakPassword() {
        return "weak";
    }

    public static String uniqueEmail(String prefix) {
        return prefix.toLowerCase() + "." + uniqueSuffix() + "@example.com";
    }

    public static String withoutPassword() {
        return "";
    }
}
