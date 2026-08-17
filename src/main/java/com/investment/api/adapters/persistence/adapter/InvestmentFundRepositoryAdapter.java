package com.investment.api.adapters.persistence.adapter;

import com.investment.api.adapters.persistence.document.InvestmentFundDocument;
import com.investment.api.adapters.persistence.mapper.InvestmentFundRepositoryMapper;
import com.investment.api.adapters.persistence.repository.InvestmentFundMongoRepository;
import com.investment.api.application.ports.out.InvestmentFundRepository;
import com.investment.api.domain.model.InvestmentFund;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class InvestmentFundRepositoryAdapter implements InvestmentFundRepository {

    private final InvestmentFundMongoRepository repository;
    private final InvestmentFundRepositoryMapper mapper = InvestmentFundRepositoryMapper.INSTANCE;

    public InvestmentFundRepositoryAdapter(InvestmentFundMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<InvestmentFund> findById(String id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public InvestmentFund save(InvestmentFund fund) {
        InvestmentFundDocument saved = repository.save(mapper.toDocument(fund));
        return mapper.toDomain(saved);
    }
}
