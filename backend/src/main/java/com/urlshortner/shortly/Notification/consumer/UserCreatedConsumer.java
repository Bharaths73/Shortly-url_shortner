package com.urlshortner.shortly.Notification.consumer;

import com.urlshortner.shortly.Auth.events.UserCreatedEvent;
import com.urlshortner.shortly.Notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserCreatedConsumer {
    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${kafka.topic.user-created}",
            groupId = "url-notification-group",
            containerFactory = "userCreatedKafkaListenerContainerFactory",
            properties = {
                    "max.poll.records=20"
            }
    )
    public void consumeUserCreated(UserCreatedEvent event) {
        log.info("Rece ived User creation event: {}", event.getEventId());
        notificationService.sendUserCreatedNotification(event);
        log.info("User creation notification processed: {}", event.getEventId());
    }
}
