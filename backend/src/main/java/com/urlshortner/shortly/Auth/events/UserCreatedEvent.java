package com.urlshortner.shortly.Auth.events;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreatedEvent {
    private UUID eventId;
    private String email;
    private String token;
}
