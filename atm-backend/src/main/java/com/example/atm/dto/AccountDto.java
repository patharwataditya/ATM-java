package com.example.atm.dto;

import java.math.BigDecimal;

public class AccountDto {
    private Long id;
    private String type;
    private BigDecimal balance;
    private String currency;

    public AccountDto() {
    }

    public AccountDto(Long id, String type, BigDecimal balance, String currency) {
        this.id = id;
        this.type = type;
        this.balance = balance;
        this.currency = currency;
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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
