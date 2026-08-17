package com.investment.api.domain.model;

import com.investment.api.domain.enums.BusinessCode;
import com.investment.api.domain.enums.TransactionType;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TransactionTest {

    @Test
    void opening_shouldCreateOpeningTransactionWithExpectedFields() {
        Transaction transaction = Transaction.opening("client-1", "fund-1", "Growth Fund", new BigDecimal("150.00"));

        assertNull(transaction.getId());
        assertEquals("client-1", transaction.getClientId());
        assertEquals("fund-1", transaction.getFundId());
        assertEquals("Growth Fund", transaction.getFundName());
        assertEquals(TransactionType.OPENING, transaction.getType());
        assertEquals(new BigDecimal("150.00"), transaction.getAmount());
        assertNotNull(transaction.getCreatedAt());
        assertEquals(BusinessCode.FUND_SUBSCRIPTION_OPENED.getCode(), transaction.getDetails());
    }

    @Test
    void cancellation_shouldCreateCancellationTransactionWithExpectedFields() {
        Transaction transaction = Transaction.cancellation("client-1", "fund-1", "Growth Fund", new BigDecimal("150.00"));

        assertNull(transaction.getId());
        assertEquals("client-1", transaction.getClientId());
        assertEquals("fund-1", transaction.getFundId());
        assertEquals("Growth Fund", transaction.getFundName());
        assertEquals(TransactionType.CANCELLATION, transaction.getType());
        assertEquals(new BigDecimal("150.00"), transaction.getAmount());
        assertNotNull(transaction.getCreatedAt());
        assertEquals(BusinessCode.FUND_SUBSCRIPTION_CANCELLED.getCode(), transaction.getDetails());
    }

    @Test
    void opening_shouldAllowNullAmountAndStillSetFactoryFields() {
        Transaction transaction = Transaction.opening("client-1", "fund-1", "Growth Fund", null);

        assertEquals(TransactionType.OPENING, transaction.getType());
        assertNull(transaction.getAmount());
        assertNotNull(transaction.getCreatedAt());
        assertEquals(BusinessCode.FUND_SUBSCRIPTION_OPENED.getCode(), transaction.getDetails());
    }

    @Test
    void cancellation_shouldAllowNullAmountAndStillSetFactoryFields() {
        Transaction transaction = Transaction.cancellation("client-1", "fund-1", "Growth Fund", null);

        assertEquals(TransactionType.CANCELLATION, transaction.getType());
        assertNull(transaction.getAmount());
        assertNotNull(transaction.getCreatedAt());
        assertEquals(BusinessCode.FUND_SUBSCRIPTION_CANCELLED.getCode(), transaction.getDetails());
    }

    @Test
    void settersAndGetters_shouldPersistAllFields() {
        Transaction transaction = new Transaction();

        transaction.setId("transaction-1");
        transaction.setClientId("client-1");
        transaction.setFundId("fund-1");
        transaction.setFundName("Growth Fund");
        transaction.setType(TransactionType.OPENING);
        transaction.setAmount(new BigDecimal("99.99"));
        transaction.setCreatedAt(java.time.Instant.parse("2026-08-17T10:15:30Z"));
        transaction.setDetails("Fund subscription opened");

        assertEquals("transaction-1", transaction.getId());
        assertEquals("client-1", transaction.getClientId());
        assertEquals("fund-1", transaction.getFundId());
        assertEquals("Growth Fund", transaction.getFundName());
        assertEquals(TransactionType.OPENING, transaction.getType());
        assertEquals(new BigDecimal("99.99"), transaction.getAmount());
        assertEquals(java.time.Instant.parse("2026-08-17T10:15:30Z"), transaction.getCreatedAt());
        assertEquals("Fund subscription opened", transaction.getDetails());
    }

    @Test
    void constructor_shouldAllowNullOptionalFields() {
        Transaction transaction = new Transaction(null, null, null, null, null, null, null);

        assertNull(transaction.getClientId());
        assertNull(transaction.getFundId());
        assertNull(transaction.getFundName());
        assertNull(transaction.getType());
        assertNull(transaction.getAmount());
        assertNull(transaction.getCreatedAt());
        assertNull(transaction.getDetails());
    }
}
