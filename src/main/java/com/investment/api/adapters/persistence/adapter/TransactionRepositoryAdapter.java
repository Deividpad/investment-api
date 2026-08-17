package com.investment.api.adapters.persistence.adapter;

import com.investment.api.adapters.persistence.document.TransactionDocument;
import com.investment.api.adapters.persistence.mapper.TransactionRepositoryMapper;
import com.investment.api.adapters.persistence.repository.TransactionMongoRepository;
import com.investment.api.application.ports.out.TransactionRepository;
import com.investment.api.domain.model.Transaction;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final TransactionMongoRepository repository;
    private final TransactionRepositoryMapper mapper = TransactionRepositoryMapper.INSTANCE;

    public TransactionRepositoryAdapter(TransactionMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionDocument saved = repository.save(mapper.toDocument(transaction));
        return mapper.toDomain(saved);
    }

    @Override
    public List<Transaction> findByClientIdOrderByCreatedAtDesc(String clientId) {
        return mapper.toListDomain(repository.findByClientIdOrderByCreatedAtDesc(clientId));
    }
}
