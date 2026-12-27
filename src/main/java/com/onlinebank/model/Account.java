package com.onlinebank.model;

import java.math.BigDecimal;

public class Account {
    private final long id;
    private final String accountNumber;
    private final long userId;
    private final BigDecimal balance;

    public Account(long id, String accountNumber, long userId, BigDecimal balance) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.balance = balance;
    }

    public long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public long getUserId() { return userId; }
    public BigDecimal getBalance() { return balance; }
}
