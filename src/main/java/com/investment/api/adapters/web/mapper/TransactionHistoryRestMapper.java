package com.investment.api.adapters.web.mapper;

import com.investment.api.adapters.web.dto.response.TransactionHistoryResponseDTO;
import com.investment.api.application.result.TransactionHistoryResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface TransactionHistoryRestMapper {

    TransactionHistoryRestMapper INSTANCE = Mappers.getMapper(TransactionHistoryRestMapper.class);

    TransactionHistoryResponseDTO toDTO(TransactionHistoryResult result);
    List<TransactionHistoryResponseDTO> toListDTO(List<TransactionHistoryResult> result);
}
