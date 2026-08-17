package com.investment.api.application.service;

import com.investment.api.application.ports.out.TransactionRepository;
import com.investment.api.application.result.TransactionHistoryResult;
import com.investment.api.domain.enums.TransactionType;
import com.investment.api.domain.model.Transaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionHistoryServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    private TransactionHistoryService service;

    @BeforeEach
    void setUp() {
        service = new TransactionHistoryService(transactionRepository);
    }

    @Test
    void execute_shouldReturnMappedHistoryInRepositoryOrder() {
        Instant first = Instant.parse("2026-08-17T10:00:00Z");
        Instant second = Instant.parse("2026-08-17T10:30:00Z");

        Transaction secondTransaction = new Transaction(
                "client-1",
                "fund-2",
                "Income Fund",
                TransactionType.CANCELLATION,
                new BigDecimal("250.00"),
                second,
                "Fund subscription cancelled"
        );
        secondTransaction.setId("transaction-2");

        Transaction firstTransaction = new Transaction(
                "client-1",
                "fund-1",
                "Growth Fund",
                TransactionType.OPENING,
                new BigDecimal("100.00"),
                first,
                "Fund subscription opened"
        );
        firstTransaction.setId("transaction-1");

        when(transactionRepository.findByClientIdOrderByCreatedAtDesc("client-1"))
                .thenReturn(List.of(secondTransaction, firstTransaction));

        List<TransactionHistoryResult> result = service.execute("client-1");

        assertEquals(2, result.size());
        assertEquals("transaction-2", result.get(0).transactionId());
        assertEquals(TransactionType.CANCELLATION, result.get(0).type());
        assertEquals("fund-2", result.get(0).fundId());
        assertEquals("Income Fund", result.get(0).fundName());
        assertEquals(new BigDecimal("250.00"), result.get(0).amount());
        assertEquals(second, result.get(0).date());
        assertEquals("Fund subscription cancelled", result.get(0).details());

        assertEquals("transaction-1", result.get(1).transactionId());
        assertEquals(TransactionType.OPENING, result.get(1).type());
        assertEquals("fund-1", result.get(1).fundId());
        assertEquals("Growth Fund", result.get(1).fundName());
        assertEquals(new BigDecimal("100.00"), result.get(1).amount());
        assertEquals(first, result.get(1).date());
        assertEquals("Fund subscription opened", result.get(1).details());

        verify(transactionRepository).findByClientIdOrderByCreatedAtDesc("client-1");
    }

    @Test
    void execute_shouldReturnEmptyListWhenNoHistoryExists() {
        when(transactionRepository.findByClientIdOrderByCreatedAtDesc("client-1"))
                .thenReturn(List.of());

        List<TransactionHistoryResult> result = service.execute("client-1");

        assertTrue(result.isEmpty());
        verify(transactionRepository).findByClientIdOrderByCreatedAtDesc("client-1");
    }

    @Test
    void execute_shouldPreserveNullFieldsFromTransactionProjection() {
        Transaction transaction = new Transaction(
                "client-1",
                null,
                null,
                null,
                null,
                null,
                null
        );
        transaction.setId("transaction-1");

        when(transactionRepository.findByClientIdOrderByCreatedAtDesc("client-1"))
                .thenReturn(List.of(transaction));

        List<TransactionHistoryResult> result = service.execute("client-1");

        assertEquals(1, result.size());
        assertEquals("transaction-1", result.get(0).transactionId());
        assertEquals(null, result.get(0).type());
        assertEquals(null, result.get(0).fundId());
        assertEquals(null, result.get(0).fundName());
        assertEquals(null, result.get(0).amount());
        assertEquals(null, result.get(0).date());
        assertEquals(null, result.get(0).details());
    }
}
