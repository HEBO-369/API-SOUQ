package com.apisouq.backend.features.ratelimit;

public final class RateLimitKeys {

    public static final String RATE_LIMIT_PREFIX = "ratelimit:";
    public static final String QUOTA_PREFIX = "quota:";

    public static final long WINDOW_MILLIS = 60_000L;
    public static final long WINDOW_SECONDS = 60L;

    private RateLimitKeys() {
    }

    public static String rateLimitKey(Integer subscriptionId, long epochMinute) {
        return RATE_LIMIT_PREFIX + subscriptionId + ":" + epochMinute;
    }

    public static String quotaKey(Integer subscriptionId) {
        return QUOTA_PREFIX + subscriptionId;
    }

    public static String quotaScanPattern() {
        return QUOTA_PREFIX + "*";
    }

    public static Integer subscriptionIdFromQuotaKey(String key) {
        if (key == null || !key.startsWith(QUOTA_PREFIX)) {
            return null;
        }
        try {
            return Integer.valueOf(key.substring(QUOTA_PREFIX.length()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
