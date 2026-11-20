package com.apisouq.backend.features.bounty.enums;

public enum BountyStatus {
    OPEN,
    IN_REVIEW,
    FULFILLED,
    CLOSED,
    PENDING,
    REJECTED;

    public static boolean isPublicStatus(BountyStatus status) {
        return status == OPEN
                || status == IN_REVIEW
                || status == FULFILLED
                || status == CLOSED;
    }
}
