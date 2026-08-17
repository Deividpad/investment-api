package com.investment.api.adapters.persistence.mapper;

import com.investment.api.adapters.persistence.document.InvestmentFundDocument;
import com.investment.api.domain.model.InvestmentFund;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface InvestmentFundRepositoryMapper {
    InvestmentFundRepositoryMapper INSTANCE = Mappers.getMapper(InvestmentFundRepositoryMapper.class);

    InvestmentFundDocument toDocument(InvestmentFund investmentFund);
    InvestmentFund toDomain(InvestmentFundDocument investmentFundDocument);
}
