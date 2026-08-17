package com.investment.api.adapters.persistence.adapter;

import com.investment.api.adapters.persistence.document.TransactionDocument;
import com.investment.api.adapters.persistence.repository.TransactionMongoRepository;
import com.investment.api.domain.enums.TransactionType;
import com.investment.api.domain.model.Transaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionRepositoryAdapterTest {

    @Mock
    private TransactionMongoRepository repository;

    private TransactionRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new TransactionRepositoryAdapter(repository);
    }

    @Test
    void save_shouldMapDomainTransactionToDocumentAndBackToDomain() {
        Transaction transaction = new Transaction(
                "client-1",
                "fund-1",
                "Growth Fund",
                TransactionType.OPENING,
                new BigDecimal("100.00"),
                Instant.parse("2026-08-17T10:00:00Z"),
                "Fund subscription opened"
        );
        transaction.setId("transaction-1");

        when(repository.save(any(TransactionDocument.class))).thenAnswer(invocation -> {
            TransactionDocument document = invocation.getArgument(0, TransactionDocument.class);
            document.setId("transaction-1");
            return document;
        });

        Transaction result = adapter.save(transaction);

        ArgumentCaptor<TransactionDocument> captor = ArgumentCaptor.forClass(TransactionDocument.class);
        verify(repository).save(captor.capture());
        TransactionDocument savedDocument = captor.getValue();
        assertEquals("transaction-1", savedDocument.getId());
        assertEquals("client-1", savedDocument.getClientId());
        assertEquals("fund-1", savedDocument.getFundId());
        assertEquals("Growth Fund", savedDocument.getFundName());
        assertEquals(TransactionType.OPENING, savedDocument.getType());
        assertEquals(new BigDecimal("100.00"), savedDocument.getAmount());
        assertEquals(Instant.parse("2026-08-17T10:00:00Z"), savedDocument.getCreatedAt());
        assertEquals("Fund subscription opened", savedDocument.getDetails());

        assertEquals("transaction-1", result.getId());
        assertEquals("client-1", result.getClientId());
        assertEquals("fund-1", result.getFundId());
        assertEquals("Growth Fund", result.getFundName());
        assertEquals(TransactionType.OPENING, result.getType());
        assertEquals(new BigDecimal("100.00"), result.getAmount());
        assertEquals(Instant.parse("2026-08-17T10:00:00Z"), result.getCreatedAt());
        assertEquals("Fund subscription opened", result.getDetails());
    }

    @Test
    void findByClientIdOrderByCreatedAtDesc_shouldReturnMappedTransactionsInRepositoryOrder() {
        TransactionDocument first = new TransactionDocument();
        first.setId("transaction-2");
        first.setClientId("client-1");
        first.setFundId("fund-2");
        first.setFundName("Income Fund");
        first.setType(TransactionType.CANCELLATION);
        first.setAmount(new BigDecimal("250.00"));
        first.setCreatedAt(Instant.parse("2026-08-17T11:00:00Z"));
        first.setDetails("Fund subscription cancelled");

        TransactionDocument second = new TransactionDocument();
        second.setId("transaction-1");
        second.setClientId("client-1");
        second.setFundId("fund-1");
        second.setFundName("Growth Fund");
        second.setType(TransactionType.OPENING);
        second.setAmount(new BigDecimal("100.00"));
        second.setCreatedAt(Instant.parse("2026-08-17T10:00:00Z"));
        second.setDetails("Fund subscription opened");

        when(repository.findByClientIdOrderByCreatedAtDesc("client-1")).thenReturn(List.of(first, second));

        List<Transaction> result = adapter.findByClientIdOrderByCreatedAtDesc("client-1");

        assertEquals(2, result.size());
        assertEquals("transaction-2", result.get(0).getId());
        assertEquals("fund-2", result.get(0).getFundId());
        assertEquals(TransactionType.CANCELLATION, result.get(0).getType());
        assertEquals("transaction-1", result.get(1).getId());
        assertEquals("fund-1", result.get(1).getFundId());
        assertEquals(TransactionType.OPENING, result.get(1).getType());

        verify(repository).findByClientIdOrderByCreatedAtDesc("client-1");
    }

    @Test
    void findByClientIdOrderByCreatedAtDesc_shouldReturnEmptyListWhenNoTransactionsExist() {
        when(repository.findByClientIdOrderByCreatedAtDesc("client-1")).thenReturn(List.of());

        List<Transaction> result = adapter.findByClientIdOrderByCreatedAtDesc("client-1");

        assertTrue(result.isEmpty());
        verify(repository).findByClientIdOrderByCreatedAtDesc("client-1");
    }
}
