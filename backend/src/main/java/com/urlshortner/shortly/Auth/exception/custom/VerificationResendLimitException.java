package com.urlshortner.shortly.Auth.exception.custom;

import lombok.Getter;

@Getter
public class VerificationResendLimitException extends RuntimeException {
    private final long retryAfterSeconds;

    public VerificationResendLimitException(long retryAfterSeconds) {
        super("Please wait " + retryAfterSeconds + " seconds before requesting another email");
        this.retryAfterSeconds = retryAfterSeconds;
    }
}
