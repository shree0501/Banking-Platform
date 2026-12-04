package com.bank.account.service;

import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.event.TransactionEvent;
import com.bank.account.model.Account;
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.AccountSummary;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private final AccountRepository repository;

    public AccountService(AccountRepository repository) { this.repository = repository; }

    @Transactional
    public Account create(CreateAccountRequest req) {
        Account a = new Account();
        a.setAccountNumber("AC" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        a.setHolderName(req.holderName());
        a.setType(req.type());
        a.setBalance(req.initialDeposit());
        return repository.save(a);
    }

    public List<Account> findAll(String name) {
        return (name == null || name.isBlank()) ? repository.findAll() : repository.searchByHolder(name);
    }

    public Account get(String accountNumber) {
        return repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found: " + accountNumber));
    }

    public List<AccountSummary> summary() { return repository.getSummary(); }

    /** Java Streams + lambdas: total balance grouped by account type. */
    public Map<String, BigDecimal> totalsByType() {
        return repository.findAll().stream().collect(Collectors.groupingBy(
                a -> a.getType().name(),
                Collectors.reducing(BigDecimal.ZERO, Account::getBalance, BigDecimal::add)));
    }

    /** Applies a transfer coming from Kafka. */
    @Transactional
    public void applyTransaction(TransactionEvent e) {
        Account from = repository.findByAccountNumber(e.fromAccount()).orElse(null);
        Account to = repository.findByAccountNumber(e.toAccount()).orElse(null);
        if (from == null || to == null) {
            log.warn("Transaction {} skipped: account not found", e.transactionId());
            return;
        }
        if (from.getBalance().compareTo(e.amount()) < 0) {
            log.warn("Transaction {} skipped: insufficient funds", e.transactionId());
            return;
        }
        from.setBalance(from.getBalance().subtract(e.amount()));
        to.setBalance(to.getBalance().add(e.amount()));
        repository.saveAll(List.of(from, to));
        log.info("Transaction {} applied: {} -> {} ({})", e.transactionId(), e.fromAccount(), e.toAccount(), e.amount());
    }
}
