package com.investment.api.adapters.persistence.document;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "clients")
public class ClientDocument {
    @Id
    private String id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private BigDecimal initialBalance;
    private String notificationChannel;

    public ClientDocument() {
    }
}
