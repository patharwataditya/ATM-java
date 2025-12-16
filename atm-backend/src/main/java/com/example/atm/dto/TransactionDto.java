package com.example.atm.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class TransactionDto {
    private Long id;
    private String type;
    private BigDecimal amount;
    private String currency;
    private Long fromAccountId;
    private Long toAccountId;
    private String status;
    private Instant createdAt;
    private String description;

    public TransactionDto() {
    }

    public TransactionDto(Long id, String type, BigDecimal amount, String currency, Long fromAccountId, Long toAccountId, String status, Instant createdAt, String description) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.status = status;
        this.createdAt = createdAt;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(Long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
