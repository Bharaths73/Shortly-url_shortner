package com.urlshortner.shortly.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaProducerConfig {

    @Value("${kafka.partitions.short-url-created}")
    private int partitionsShortUrlCreated;
    @Value("${kafka.partitions.short-url-clicked}")
    private int partitionsShortUrlClicked;
    @Value("${kafka.partitions.user-created}")
    private int partitionsUserCreated;
    @Value("${kafka.replicas}")
    private int replicaFactor;

    @Value("${kafka.topic.short-url-clicked}")
    private String SHORT_URL_CLICKED_TOPIC;
    @Value("${kafka.topic.short-url-created}")
    private String SHORT_URL_CREATED_TOPIC;
    @Value("${kafka.topic.user-created}")
    private String USER_CREATED_TOPIC;

    @Bean
    public NewTopic createTopicShortUrlClicked() {
        return TopicBuilder
                .name(SHORT_URL_CLICKED_TOPIC)
                .partitions(partitionsShortUrlClicked)
                .replicas(replicaFactor)
                .config(TopicConfig.RETENTION_MS_CONFIG, "259200000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, "delete")
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.SEGMENT_BYTES_CONFIG, "1073741824")
                .build();
    }

    @Bean
    public NewTopic createTopicShortUrlCreated() {
        return TopicBuilder
                .name(SHORT_URL_CREATED_TOPIC)
                .partitions(partitionsShortUrlCreated)
                .replicas(replicaFactor)
                .config(TopicConfig.RETENTION_MS_CONFIG, "259200000")//3days
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, "delete")
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.SEGMENT_BYTES_CONFIG, "1073741824")//1gb
                .build();
    }

    @Bean
    public NewTopic createTopicUserCreated() {
        return TopicBuilder
                .name(USER_CREATED_TOPIC)
                .partitions(partitionsUserCreated)
                .replicas(replicaFactor)
                .config(TopicConfig.RETENTION_MS_CONFIG, "259200000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, "delete")
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .config(TopicConfig.SEGMENT_BYTES_CONFIG, "1073741824")
                .build();
    }
}
