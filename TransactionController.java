package com.bank.transaction.controller;

import com.bank.transaction.dto.TransferRequest;
import com.bank.transaction.model.Transaction;
import com.bank.transaction.service.TransactionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Transaction transfer(@Valid @RequestBody TransferRequest request) { return service.submit(request); }

    @GetMapping
    public List<Transaction> all() { return service.all(); }

    @GetMapping("/account/{accountNumber}")
    public List<Transaction> history(@PathVariable String accountNumber) { return service.history(accountNumber); }
}
