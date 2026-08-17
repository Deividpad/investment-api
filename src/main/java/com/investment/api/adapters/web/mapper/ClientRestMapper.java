package com.investment.api.adapters.web.mapper;

import com.investment.api.adapters.web.dto.request.CreateClientRequestDTO;
import com.investment.api.adapters.web.dto.response.CreateClientResponseDTO;
import com.investment.api.application.command.CreateClientCommand;
import com.investment.api.application.result.CreateClientResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ClientRestMapper {

    ClientRestMapper INSTANCE = Mappers.getMapper(ClientRestMapper.class);

    CreateClientCommand toCommand(CreateClientRequestDTO dto);
    CreateClientResponseDTO toDTO(CreateClientResult result);
}
