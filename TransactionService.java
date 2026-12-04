package com.bank.transaction.service;

import com.bank.transaction.dto.TransferRequest;
import com.bank.transaction.event.TransactionEvent;
import com.bank.transaction.model.Transaction;
import com.bank.transaction.repository.TransactionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransactionService {
    public static final String TOPIC = "transactions";
    private final TransactionRepository repository;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public TransactionService(TransactionRepository repository, KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.repository = repository;
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @Transactional
    public Transaction submit(TransferRequest req) {
        if (req.fromAccount().equals(req.toAccount())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot transfer to the same account");
        }
        Transaction tx = new Transaction();
        tx.setFromAccount(req.fromAccount());
        tx.setToAccount(req.toAccount());
        tx.setAmount(req.amount());
        Transaction saved = repository.save(tx);
        try {
            String json = mapper.writeValueAsString(
                    new TransactionEvent(saved.getId(), saved.getFromAccount(), saved.getToAccount(), saved.getAmount()));
            kafka.send(TOPIC, saved.getFromAccount(), json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialise event", e);
        }
        return saved;
    }

    public List<Transaction> history(String accountNumber) {
        return repository.findByFromAccountOrToAccountOrderByCreatedAtDesc(accountNumber, accountNumber);
    }

    public List<Transaction> all() { return repository.findAll(); }
}
