package com.apisouq.backend.common.exception;

public class BountyNotFoundException extends RuntimeException {
    public BountyNotFoundException() {
        super("Bounty not found");
    }
}
