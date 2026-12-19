package com.urlshortner.shortly.Auth.producer;

import com.urlshortner.shortly.Auth.events.UserCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class UserCreatedProducer {
    private final KafkaTemplate<String, UserCreatedEvent> kafkaTemplate;

    @Value("${kafka.topic.user-created}")
    private String USER_CREATED_TOPIC;

    @Async("notificationExecutor")
    public void sendUserCreatedEvent(UserCreatedEvent userCreatedEvent) {
        try {
            kafkaTemplate.send(USER_CREATED_TOPIC, userCreatedEvent)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to send user created event: {}", ex.getMessage());
                        } else {
                            log.debug(
                                    "Click event published successfully. EventId={}, Partition={}, Offset={}",
                                    userCreatedEvent.getEventId(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset()
                            );
                        }
                    });
        } catch (Exception e) {
            log.error("Exception while sending user created event: {}", e.getMessage());
        }
    }
}
