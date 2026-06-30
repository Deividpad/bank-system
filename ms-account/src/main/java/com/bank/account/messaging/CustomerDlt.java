package com.bank.account.messaging;

import com.bank.account.dto.events.CustomerReferenceEventDTO;
import com.bank.account.util.KafkaTopics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CustomerDlt {

    @KafkaListener(topics = KafkaTopics.CUSTOMER_EVENTS_DLT)
    public void consume(String event) {
        log.error("Message moved to DLT: {}", event);
        // Later:
        // persist to audit table
        // create incident
        // notify monitoring
    }
}