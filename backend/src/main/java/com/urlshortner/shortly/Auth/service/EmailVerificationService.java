package com.urlshortner.shortly.Auth.service;

import com.urlshortner.shortly.Auth.Utility.VerificationResendLimiter;
import com.urlshortner.shortly.Auth.Utility.VerificationTokenService;
import com.urlshortner.shortly.Auth.entities.User;
import com.urlshortner.shortly.Auth.events.UserCreatedEvent;
import com.urlshortner.shortly.Auth.producer.UserCreatedProducer;
import com.urlshortner.shortly.Auth.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final UserRepo userRepository;
    private final VerificationResendLimiter resendLimiter;
    private final VerificationTokenService tokenService;
    private final UserCreatedProducer producer;

    public void resendVerificationEmail(String email) {
        String normalizedEmail = email
                .trim()
                .toLowerCase(Locale.ROOT);
        userRepository.findByEmail(normalizedEmail)
                .filter(user -> !user.isVerified())
                .ifPresent(user -> {
                    resendLimiter.acquire(user.getId());
                    createTokenAndPublish(user);
                });
    }

    public void sendInitialVerificationEmail(User user) {
        resendLimiter.acquire(user.getId());
        createTokenAndPublish(user);
    }

    private void createTokenAndPublish(User user) {
        String rawToken = tokenService.create(user.getId());
        UserCreatedEvent event = UserCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .token(rawToken)
                .email(user.getEmail())
                .build();
        producer.sendUserCreatedEvent(event);
    }
}
