package com.investment.api.domain.model;

import com.investment.api.domain.enums.BusinessCode;
import com.investment.api.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

public class Transaction {

    private String id;
    private String clientId;
    private String fundId;
    private String fundName;
    private TransactionType type;
    private BigDecimal amount;
    private Instant createdAt;
    private String details;

    public Transaction() {
    }

    public Transaction(String clientId, String fundId, String fundName,
                       TransactionType type, BigDecimal amount, Instant createdAt, String details) {
        this.clientId = clientId;
        this.fundId = fundId;
        this.fundName = fundName;
        this.type = type;
        this.amount = amount;
        this.createdAt = createdAt;
        this.details = details;
    }

    public static Transaction opening(String clientId, String fundId, String fundName, BigDecimal amount) {
        return new Transaction(clientId, fundId, fundName, TransactionType.OPENING, amount, Instant.now(),
                BusinessCode.FUND_SUBSCRIPTION_OPENED.getCode());
    }

    public static Transaction cancellation(String clientId, String fundId, String fundName, BigDecimal amount) {
        return new Transaction(clientId, fundId, fundName, TransactionType.CANCELLATION, amount, Instant.now(),
                BusinessCode.FUND_SUBSCRIPTION_CANCELLED.getCode());
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getFundId() {
        return fundId;
    }

    public void setFundId(String fundId) {
        this.fundId = fundId;
    }

    public String getFundName() {
        return fundName;
    }

    public void setFundName(String fundName) {
        this.fundName = fundName;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
