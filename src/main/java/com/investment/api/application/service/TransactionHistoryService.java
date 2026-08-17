package com.investment.api.application.service;

import com.investment.api.application.ports.in.TransactionHistoryUseCase;
import com.investment.api.application.ports.out.TransactionRepository;
import com.investment.api.application.result.TransactionHistoryResult;
import com.investment.api.domain.model.Transaction;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TransactionHistoryService implements TransactionHistoryUseCase {

    private final TransactionRepository transactionRepository;

    public TransactionHistoryService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public List<TransactionHistoryResult> execute(String clientId) {
        return transactionRepository.findByClientIdOrderByCreatedAtDesc(clientId)
                .stream()
                .map(this::toResult)
                .toList();
    }

    private TransactionHistoryResult toResult(Transaction transaction) {
        return new TransactionHistoryResult(
                transaction.getId(),
                transaction.getType(),
                transaction.getFundId(),
                transaction.getFundName(),
                transaction.getAmount(),
                transaction.getCreatedAt(),
                transaction.getDetails()
        );
    }
}
