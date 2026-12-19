package com.urlshortner.shortly.Auth.Utility;

import com.urlshortner.shortly.Auth.exception.custom.EmailNotVerifiedException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationTokenService {

    private static final Duration TOKEN_TTL = Duration.ofMinutes(15);
    private static final String TOKEN_PREFIX = "email-verification:token:";
    private static final String USER_PREFIX = "email-verification:user:";
    private final StringRedisTemplate redisTemplate;
    private final VerificationTokenUtility tokenUtility;

    public String create(UUID userId) {
        String rawToken = tokenUtility.generateToken();
        String tokenHash = tokenUtility.hash(rawToken);
        String userKey = USER_PREFIX + userId;
        String previousTokenHash = redisTemplate.opsForValue().get(userKey);
        if (previousTokenHash != null) {
            redisTemplate.delete(
                    TOKEN_PREFIX + previousTokenHash
            );
        }
        redisTemplate.opsForValue().set(
                TOKEN_PREFIX + tokenHash,
                userId.toString(),
                TOKEN_TTL
        );

        redisTemplate.opsForValue().set(
                userKey,
                tokenHash,
                TOKEN_TTL
        );
        return rawToken;
    }

    public UUID consume(String rawToken) {
        String tokenHash = tokenUtility.hash(rawToken);
        String userId = redisTemplate.opsForValue().getAndDelete(
                TOKEN_PREFIX + tokenHash
        );
        if (userId == null) {
            throw new EmailNotVerifiedException(
                    "Verification link is invalid or expired"
            );
        }
        return UUID.fromString(userId);
    }
}
