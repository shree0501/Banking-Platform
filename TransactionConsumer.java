package com.bank.account.event;

import com.bank.account.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionConsumer {
    private static final Logger log = LoggerFactory.getLogger(TransactionConsumer.class);
    private final AccountService service;
    private final ObjectMapper mapper;

    public TransactionConsumer(AccountService service, ObjectMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "transactions")
    public void onMessage(String payload) {
        try {
            service.applyTransaction(mapper.readValue(payload, TransactionEvent.class));
        } catch (Exception ex) {
            log.error("Could not process message {}", payload, ex);
        }
    }
}
