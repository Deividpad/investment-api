package com.investment.api.domain.model;

import com.investment.api.domain.enums.SubscriptionStatus;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

public class FundSubscription {

    private String id;
    private String clientId;
    private String fundId;
    private String fundName;
    private BigDecimal investedAmount;
    private Instant subscribedAt;
    private Instant cancelledAt;
    private SubscriptionStatus status;

    public FundSubscription() {
    }

    public void activate(BigDecimal investedAmount) {
        this.investedAmount = investedAmount;
        this.subscribedAt = Instant.now();
        this.cancelledAt = null;
        this.status = SubscriptionStatus.ACTIVE;
    }

    public void cancel() {
        this.cancelledAt = Instant.now();
        this.status = SubscriptionStatus.CANCELLED;
    }

    public boolean isActive() {
        return SubscriptionStatus.ACTIVE.equals(status);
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

    public BigDecimal getInvestedAmount() {
        return investedAmount;
    }

    public void setInvestedAmount(BigDecimal investedAmount) {
        this.investedAmount = investedAmount;
    }

    public Instant getSubscribedAt() {
        return subscribedAt;
    }

    public void setSubscribedAt(Instant subscribedAt) {
        this.subscribedAt = subscribedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(Instant cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }
}
