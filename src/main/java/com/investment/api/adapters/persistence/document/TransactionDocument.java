package com.investment.api.adapters.persistence.document;

import com.investment.api.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "transactions")
public class TransactionDocument {

    @Id
    private String id;
    private String clientId;
    private String fundId;
    private String fundName;
    private TransactionType type;
    private BigDecimal amount;
    private Instant createdAt;
    private String details;
}
