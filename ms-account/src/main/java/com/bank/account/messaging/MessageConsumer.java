package com.bank.account.messaging;

import com.bank.account.dto.events.CustomerReferenceEventDTO;
import com.bank.account.service.CustomerReferenceService;
import com.bank.account.util.KafkaTopics;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageConsumer {

    private final CustomerReferenceService customerReferenceService;

    @KafkaListener(topics = KafkaTopics.CUSTOMER_EVENTS)
    public void consume(CustomerReferenceEventDTO event) {
        customerReferenceService.createReference(event);
    }
}