package com.bank.transaction.event;

import java.math.BigDecimal;

public record TransactionEvent(Long transactionId, String fromAccount, String toAccount, BigDecimal amount) {}
