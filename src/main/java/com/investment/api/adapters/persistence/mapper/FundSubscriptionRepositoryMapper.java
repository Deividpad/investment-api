package com.investment.api.adapters.persistence.mapper;

import com.investment.api.adapters.persistence.document.FundSubscriptionDocument;
import com.investment.api.domain.model.FundSubscription;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Component;

@Mapper
public interface FundSubscriptionRepositoryMapper {
    FundSubscriptionRepositoryMapper INSTANCE = Mappers.getMapper(FundSubscriptionRepositoryMapper.class);

    FundSubscriptionDocument toDocument(FundSubscription subscription);
    FundSubscription toDomain(FundSubscriptionDocument document);
}
