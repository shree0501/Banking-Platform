package com.bank.account.repository;

import java.math.BigDecimal;

public interface AccountSummary {
    String getAccType();
    BigDecimal getTotalBalance();
    Long getAccCount();
}
