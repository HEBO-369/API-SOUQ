package com.apisouq.backend.features.bounty.enums;

public enum BountyStatus {
    PENDING,
    OPEN,
    FULFILLED,
    CLOSED,
    REJECTED;

    public static boolean isPublicStatus(BountyStatus status) {
        return status == OPEN
                || status == FULFILLED
                || status == CLOSED;
    }
}
