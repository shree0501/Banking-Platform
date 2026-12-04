package com.bank.account.dto;

import com.bank.account.model.AccountType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank String holderName,
        @NotNull AccountType type,
        @NotNull @PositiveOrZero BigDecimal initialDeposit) {}
