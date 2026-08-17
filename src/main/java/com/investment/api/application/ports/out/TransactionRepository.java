package com.investment.api.application.ports.out;

import com.investment.api.domain.model.Transaction;
import java.util.List;

public interface TransactionRepository {
    Transaction save(Transaction transaction);
    List<Transaction> findByClientIdOrderByCreatedAtDesc(String clientId);
}
