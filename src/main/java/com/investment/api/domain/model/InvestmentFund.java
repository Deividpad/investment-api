package com.investment.api.domain.model;

import com.investment.api.domain.enums.FundCategory;

import java.math.BigDecimal;
import java.util.Objects;

public class InvestmentFund {

    private String id;
    private String name;
    private BigDecimal minimumAmount;
    private FundCategory category;

    public InvestmentFund() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getMinimumAmount() {
        return minimumAmount;
    }

    public void setMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
    }

    public FundCategory getCategory() {
        return category;
    }

    public void setCategory(FundCategory category) {
        this.category = category;
    }
}
