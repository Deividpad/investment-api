package com.investment.api.adapters.persistence.document;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.Objects;

@Data
@Document(collection = "investment_fund")
public class InvestmentFundDocument {

    private String id;
    private String name;
    private BigDecimal minimumAmount;
    private String category;

    public InvestmentFundDocument() {
    }
}