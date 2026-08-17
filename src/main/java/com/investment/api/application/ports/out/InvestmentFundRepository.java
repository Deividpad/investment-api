package com.investment.api.application.ports.out;

import com.investment.api.domain.model.InvestmentFund;
import java.util.Optional;

public interface InvestmentFundRepository {
    InvestmentFund save(InvestmentFund investmentFund);
    Optional<InvestmentFund> findById(String id);
}
