package com.bank.account.messaging;

import com.bank.account.util.KafkaTopics;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.beans.factory.annotation.Value;

@EnableKafka
@Configuration
public class ConsumerConfig {

    @Value("${spring.kafka.retry.interval-ms}")
    private long retryIntervalMs;

    @Value("${spring.kafka.retry.max-attempts}")
    private long retryMaxAttempts;

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {

        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception) ->
                                new TopicPartition(
                                        KafkaTopics.CUSTOMER_EVENTS_DLT,
                                        record.partition()
                                )
                );

        FixedBackOff backOff = new FixedBackOff(retryIntervalMs, retryMaxAttempts);

        return new DefaultErrorHandler(recoverer, backOff);
    }

}