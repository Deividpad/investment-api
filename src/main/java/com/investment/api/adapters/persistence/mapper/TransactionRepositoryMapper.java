package com.investment.api.adapters.persistence.mapper;

import com.investment.api.adapters.persistence.document.TransactionDocument;
import com.investment.api.domain.model.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
public interface TransactionRepositoryMapper {
    TransactionRepositoryMapper INSTANCE = Mappers.getMapper(TransactionRepositoryMapper.class);

    Transaction toDomain(TransactionDocument document);
    List<Transaction> toListDomain(List<TransactionDocument> document);
    TransactionDocument toDocument(Transaction transaction);
}
