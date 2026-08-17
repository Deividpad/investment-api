package com.investment.api.domain.model;

import com.investment.api.domain.enums.NotificationChannel;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.exception.BusinessException;

import java.math.BigDecimal;

public class Client {

    private String id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private BigDecimal initialBalance;
    private NotificationChannel notificationChannel;

    public Client() {
    }

    public Client(String id, String fullName, String email, String phoneNumber,
                  BigDecimal initialBalance, NotificationChannel notificationChannel) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.initialBalance = initialBalance;
        this.notificationChannel = notificationChannel;
    }

    public void debit(BigDecimal amount, String fundName) {
        if (initialBalance == null || initialBalance.compareTo(amount) < 0) {
            throw new BusinessException(ResponseCode.DO_NOT_HAVE_SUFFICIENT_FUNDS.getCode() + " " + fundName);
        }
        initialBalance = initialBalance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        if (initialBalance == null) {
            initialBalance = BigDecimal.ZERO;
        }
        initialBalance = initialBalance.add(amount);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public NotificationChannel getNotificationChannel() {
        return notificationChannel;
    }

    public void setNotificationChannel(NotificationChannel notificationChannel) {
        this.notificationChannel = notificationChannel;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }
}
