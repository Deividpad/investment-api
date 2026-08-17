package com.investment.api.adapters.web.mapper;

import com.investment.api.adapters.web.dto.response.SubscribeFundResponseDTO;
import com.investment.api.application.result.SubscribeFundResult;
import com.investment.api.application.result.UnsubscribeFundResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SubscribeFundRestMapper {
    SubscribeFundRestMapper INSTANCE = Mappers.getMapper(SubscribeFundRestMapper.class);

    SubscribeFundResponseDTO toDTO(SubscribeFundResult fundSubscriptionResult);
    SubscribeFundResponseDTO toDTO(UnsubscribeFundResult fundSubscriptionResult);

}
