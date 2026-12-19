package com.urlshortner.shortly.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.kafka.autoconfigure.ConcurrentKafkaListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

@Configuration
public class KafkaConsumerConfig {

    @Value("${kafka.topic.short-url-clicked-dlt}")
    private String SHORT_CODE_CLICKED_DLT;

    @Value("${kafka.topic.short-url-created-dlt}")
    private String SHORT_CODE_CREATED_DLT;

    @Value("${kafka.partitions.short-url-clicked-dlt}")
    private int partitionsShortUrlClickedDlt;

    @Value("${kafka.replicas}")
    private int replicaFactor;

    @Value("${kafka.partitions.short-url-created-dlt}")
    private int partitionsShortUrlCreatedDlt;

    @Bean
    public NewTopic ShortCodeClickedDltTopic() {
        return TopicBuilder.name(SHORT_CODE_CLICKED_DLT)
                .partitions(partitionsShortUrlClickedDlt)
                .replicas(replicaFactor)
                .build();
    }

    @Bean
    public NewTopic ShortCodeCreatedDltTopic() {
        return TopicBuilder.name(SHORT_CODE_CREATED_DLT)
                .partitions(partitionsShortUrlCreatedDlt)
                .replicas(replicaFactor)
                .build();
    }

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate, (record, exception) -> {
            return new org.apache.kafka.common.TopicPartition(record.topic() + "-dlt", record.partition());
        });
        recoverer.setFailIfSendResultIsError(true);
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(5);
        backOff.setInitialInterval(1000L);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(10000L);
        return new DefaultErrorHandler(recoverer, backOff);
    }

    @Bean
    public DefaultErrorHandler userCreatederrorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate, (record, exception) -> {
            return new org.apache.kafka.common.TopicPartition(SHORT_CODE_CREATED_DLT, record.partition());
        });
        recoverer.setFailIfSendResultIsError(true);
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(5);
        backOff.setInitialInterval(1000L);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(10000L);
        return new DefaultErrorHandler(recoverer, backOff);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Object, Object> kafkaListenerContainerFactory(ConcurrentKafkaListenerContainerFactoryConfigurer configurer, ConsumerFactory<Object, Object> consumerFactory, DefaultErrorHandler errorHandler) {
        ConcurrentKafkaListenerContainerFactory<Object, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        configurer.configure(factory, consumerFactory);
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Object, Object> userCreatedKafkaListenerContainerFactory(ConcurrentKafkaListenerContainerFactoryConfigurer configurer, ConsumerFactory<Object, Object> consumerFactory, DefaultErrorHandler userCreatederrorHandler) {
        ConcurrentKafkaListenerContainerFactory<Object, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        configurer.configure(factory, consumerFactory);
        factory.setCommonErrorHandler(userCreatederrorHandler);
        return factory;
    }
}
