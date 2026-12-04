package com.bank.account.controller;

import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.model.Account;
import com.bank.account.service.AccountService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*")
public class AccountController {
    private final AccountService service;

    public AccountController(AccountService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Account create(@Valid @RequestBody CreateAccountRequest request) { return service.create(request); }

    @GetMapping
    public List<Account> list(@RequestParam(required = false) String name) { return service.findAll(name); }

    @GetMapping("/{accountNumber}")
    public Account get(@PathVariable String accountNumber) { return service.get(accountNumber); }

    @GetMapping("/summary")
    public List<Map<String, Object>> summary() {
        return service.summary().stream()
                .map(s -> Map.<String, Object>of("type", s.getAccType(), "totalBalance", s.getTotalBalance(), "count", s.getAccCount()))
                .toList();
    }

    @GetMapping("/totals")
    public Map<String, BigDecimal> totals() { return service.totalsByType(); }
}
