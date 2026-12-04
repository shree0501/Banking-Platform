package com.bank.transaction.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_tx_from", columnList = "fromAccount"),
        @Index(name = "idx_tx_to", columnList = "toAccount")
})
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String fromAccount;
    @Column(nullable = false) private String toAccount;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false) private String status = "SUBMITTED";
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public String getFromAccount() { return fromAccount; }
    public void setFromAccount(String v) { this.fromAccount = v; }
    public String getToAccount() { return toAccount; }
    public void setToAccount(String v) { this.toAccount = v; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal v) { this.amount = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
