package com.urlshortner.shortly.Auth.Utility;

import com.urlshortner.shortly.Auth.exception.custom.VerificationResendLimitException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class VerificationResendLimiter {
    private static final Duration COOLDOWN = Duration.ofSeconds(10);
    private static final String PREFIX = "email-verification:resend:";
    private final StringRedisTemplate redisTemplate;

    public void acquire(UUID userId) {
        String key = PREFIX + userId;
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(
                key,
                "1",
                COOLDOWN
        );
        if (!Boolean.TRUE.equals(acquired)) {
            Long remainingSeconds = redisTemplate.getExpire(
                    key,
                    TimeUnit.SECONDS
            );
            throw new VerificationResendLimitException(
                    Math.max(remainingSeconds, 1)
            );
        }
    }
}