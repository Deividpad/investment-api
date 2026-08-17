package com.investment.api.domain.model;

import com.investment.api.domain.enums.NotificationChannel;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.exception.BusinessException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientTest {

    @Test
    void debit_shouldSubtractAmountFromBalance() {
        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("500.00"), NotificationChannel.EMAIL);

        client.debit(new BigDecimal("125.50"), "Growth Fund");

        assertEquals(new BigDecimal("374.50"), client.getInitialBalance());
    }

    @Test
    void debit_shouldAllowExactBalance() {
        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("100"), NotificationChannel.EMAIL);

        client.debit(new BigDecimal("100"), "Growth Fund");

        assertEquals(BigDecimal.ZERO, client.getInitialBalance());
    }

    @Test
    void debit_shouldThrowWhenBalanceIsNull() {
        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                null, NotificationChannel.EMAIL);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> client.debit(new BigDecimal("10.00"), "Growth Fund"));

        assertEquals(ResponseCode.DO_NOT_HAVE_SUFFICIENT_FUNDS.getCode() + " Growth Fund", exception.getMessage());
        assertEquals(null, client.getInitialBalance());
    }

    @Test
    void debit_shouldThrowWhenBalanceIsLowerThanAmount() {
        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("50.00"), NotificationChannel.EMAIL);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> client.debit(new BigDecimal("100.00"), "Growth Fund"));

        assertEquals(ResponseCode.DO_NOT_HAVE_SUFFICIENT_FUNDS.getCode() + " Growth Fund", exception.getMessage());
        assertEquals(new BigDecimal("50.00"), client.getInitialBalance());
    }

    @Test
    void credit_shouldAddAmountToExistingBalance() {
        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("250.00"), NotificationChannel.EMAIL);

        client.credit(new BigDecimal("75.25"));

        assertEquals(new BigDecimal("325.25"), client.getInitialBalance());
    }

    @Test
    void credit_shouldStartFromZeroWhenBalanceIsNull() {
        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                null, NotificationChannel.EMAIL);

        client.credit(new BigDecimal("75.25"));

        assertEquals(new BigDecimal("75.25"), client.getInitialBalance());
    }
}
