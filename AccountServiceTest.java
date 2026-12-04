package com.bank.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import com.bank.account.event.TransactionEvent;
import com.bank.account.model.Account;
import com.bank.account.repository.AccountRepository;
import com.bank.account.service.AccountService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AccountServiceTest {
    private Account acc(String no, String bal) {
        Account a = new Account();
        a.setAccountNumber(no);
        a.setBalance(new BigDecimal(bal));
        return a;
    }

    @Test
    void transferMovesMoney() {
        AccountRepository repo = mock(AccountRepository.class);
        Account from = acc("A1", "500"), to = acc("A2", "100");
        when(repo.findByAccountNumber("A1")).thenReturn(Optional.of(from));
        when(repo.findByAccountNumber("A2")).thenReturn(Optional.of(to));
        new AccountService(repo).applyTransaction(new TransactionEvent(1L, "A1", "A2", new BigDecimal("200")));
        assertEquals(new BigDecimal("300"), from.getBalance());
        assertEquals(new BigDecimal("300"), to.getBalance());
    }

    @Test
    void insufficientFundsIsSkipped() {
        AccountRepository repo = mock(AccountRepository.class);
        Account from = acc("A1", "50"), to = acc("A2", "100");
        when(repo.findByAccountNumber("A1")).thenReturn(Optional.of(from));
        when(repo.findByAccountNumber("A2")).thenReturn(Optional.of(to));
        new AccountService(repo).applyTransaction(new TransactionEvent(2L, "A1", "A2", new BigDecimal("200")));
        assertEquals(new BigDecimal("50"), from.getBalance());
    }
}
