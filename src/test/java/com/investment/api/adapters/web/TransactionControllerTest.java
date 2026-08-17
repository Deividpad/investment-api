package com.investment.api.adapters.web;

import com.investment.api.adapters.web.exception.GlobalExceptionHandler;
import com.investment.api.application.ports.in.TransactionHistoryUseCase;
import com.investment.api.application.result.TransactionHistoryResult;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.enums.TransactionType;
import com.investment.api.domain.exception.BusinessException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
@Import(GlobalExceptionHandler.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionHistoryUseCase transactionHistoryUseCase;

    @Test
    void history_shouldReturnOkAndMappedTransactions() throws Exception {
        Instant firstDate = Instant.parse("2026-08-17T10:15:30Z");
        Instant secondDate = Instant.parse("2026-08-17T10:20:30Z");

        when(transactionHistoryUseCase.execute("client-1")).thenReturn(List.of(
                new TransactionHistoryResult(
                        "transaction-2",
                        TransactionType.CANCELLATION,
                        "fund-1",
                        "Growth Fund",
                        new BigDecimal("100.00"),
                        secondDate,
                        "Fund subscription cancelled"
                ),
                new TransactionHistoryResult(
                        "transaction-1",
                        TransactionType.OPENING,
                        "fund-1",
                        "Growth Fund",
                        new BigDecimal("100.00"),
                        firstDate,
                        "Fund subscription opened"
                )
        ));

        mockMvc.perform(get("/transaction/client-1/transactions"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].transactionId").value("transaction-2"))
                .andExpect(jsonPath("$[0].type").value("CANCELLATION"))
                .andExpect(jsonPath("$[0].fundId").value("fund-1"))
                .andExpect(jsonPath("$[0].fundName").value("Growth Fund"))
                .andExpect(jsonPath("$[0].amount").value(100.00))
                .andExpect(jsonPath("$[0].date").value(secondDate.toString()))
                .andExpect(jsonPath("$[0].details").value("Fund subscription cancelled"))
                .andExpect(jsonPath("$[1].transactionId").value("transaction-1"))
                .andExpect(jsonPath("$[1].type").value("OPENING"))
                .andExpect(jsonPath("$[1].date").value(firstDate.toString()));

        verify(transactionHistoryUseCase).execute(eq("client-1"));
    }

    @Test
    void history_shouldReturnEmptyArrayWhenNoTransactionsExist() throws Exception {
        when(transactionHistoryUseCase.execute("client-1")).thenReturn(List.of());

        mockMvc.perform(get("/transaction/client-1/transactions"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("[]"));

        verify(transactionHistoryUseCase).execute(eq("client-1"));
    }

    @Test
    void history_shouldTranslateBusinessExceptionToBadRequest() throws Exception {
        when(transactionHistoryUseCase.execute("client-1"))
                .thenThrow(new BusinessException(ResponseCode.CLIENT_NOT_FOUND.getCode()));

        mockMvc.perform(get("/transaction/client-1/transactions"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ResponseCode.CLIENT_NOT_FOUND.getCode()));

        verify(transactionHistoryUseCase).execute(eq("client-1"));
    }
}
