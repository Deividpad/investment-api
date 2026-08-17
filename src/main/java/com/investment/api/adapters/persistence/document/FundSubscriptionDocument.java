package com.investment.api.adapters.persistence.document;

import com.investment.api.domain.enums.SubscriptionStatus;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "fund_subscriptions")
public class FundSubscriptionDocument {

    @Id
    private String id;
    private String clientId;
    private String fundId;
    private String fundName;
    private BigDecimal investedAmount;
    private Instant subscribedAt;
    private Instant cancelledAt;
    private SubscriptionStatus status;
}
