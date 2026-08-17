package com.investment.api.adapters.persistence.mapper;

import com.investment.api.adapters.persistence.document.ClientDocument;
import com.investment.api.adapters.web.mapper.SubscribeFundRestMapper;
import com.investment.api.domain.model.Client;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Component;

@Mapper
public interface ClientRepositoryMapper {
    ClientRepositoryMapper INSTANCE = Mappers.getMapper(ClientRepositoryMapper.class);
    ClientDocument toDocument(Client client);
    Client toDomain(ClientDocument document);
}
