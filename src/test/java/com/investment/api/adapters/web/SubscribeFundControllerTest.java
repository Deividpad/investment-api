package com.investment.api.adapters.web;

import com.investment.api.adapters.web.exception.GlobalExceptionHandler;
import com.investment.api.application.command.SubscribeFundCommand;
import com.investment.api.application.ports.in.SubscribeFundUseCase;
import com.investment.api.application.ports.in.UnsubscribeFundUseCase;
import com.investment.api.application.result.SubscribeFundResult;
import com.investment.api.application.result.UnsubscribeFundResult;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.enums.SubscriptionStatus;
import com.investment.api.domain.exception.BusinessException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SubscribeFundController.class)
@Import(GlobalExceptionHandler.class)
class SubscribeFundControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SubscribeFundUseCase subscribeFundUseCase;

    @MockBean
    private UnsubscribeFundUseCase unsubscribeFundUseCase;

    @Test
    void subscribe_shouldReturnOkAndMappedResponse() throws Exception {
        when(subscribeFundUseCase.execute(any(SubscribeFundCommand.class))).thenReturn(
                new SubscribeFundResult(
                        "transaction-1",
                        "subscription-1",
                        "client-1",
                        "fund-1",
                        "Growth Fund",
                        new BigDecimal("100.00"),
                        new BigDecimal("400.00"),
                        SubscriptionStatus.ACTIVE,
                        ResponseCode.SUBSCRIPTION_CREATED_SUCCESSFULLY.getCode()
                )
        );

        mockMvc.perform(post("/fund/subscription/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "client-1",
                                  "fundId": "fund-1"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.transactionId").value("transaction-1"))
                .andExpect(jsonPath("$.subscriptionId").value("subscription-1"))
                .andExpect(jsonPath("$.clientId").value("client-1"))
                .andExpect(jsonPath("$.fundId").value("fund-1"))
                .andExpect(jsonPath("$.fundName").value("Growth Fund"))
                .andExpect(jsonPath("$.clientBalance").value(400.00))
                .andExpect(jsonPath("$.subscriptionStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.message").value(ResponseCode.SUBSCRIPTION_CREATED_SUCCESSFULLY.getCode()));
    }

    @Test
    void subscribe_shouldPassMappedCommandToUseCase() throws Exception {
        when(subscribeFundUseCase.execute(any(SubscribeFundCommand.class))).thenReturn(
                new SubscribeFundResult(
                        "transaction-1",
                        "subscription-1",
                        "client-1",
                        "fund-1",
                        "Growth Fund",
                        new BigDecimal("100.00"),
                        new BigDecimal("400.00"),
                        SubscriptionStatus.ACTIVE,
                        ResponseCode.SUBSCRIPTION_CREATED_SUCCESSFULLY.getCode()
                )
        );

        mockMvc.perform(post("/fund/subscription/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "client-1",
                                  "fundId": "fund-1"
                                }
                                """))
                .andExpect(status().isOk());

        verify(subscribeFundUseCase).execute(argThat(command ->
                "client-1".equals(command.clientId())
                        && "fund-1".equals(command.fundId())
        ));
    }

    @Test
    void unsubscribe_shouldReturnOkAndMappedResponse() throws Exception {
        when(unsubscribeFundUseCase.execute(any(SubscribeFundCommand.class))).thenReturn(
                new UnsubscribeFundResult(
                        "transaction-2",
                        "subscription-2",
                        "client-1",
                        "fund-1",
                        "Growth Fund",
                        new BigDecimal("500.00"),
                        SubscriptionStatus.CANCELLED,
                        ResponseCode.SUBSCRIPTION_CANCELLED_SUCCESSFULLY.getCode()
                )
        );

        mockMvc.perform(post("/fund/subscription/unsubscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "client-1",
                                  "fundId": "fund-1"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.transactionId").value("transaction-2"))
                .andExpect(jsonPath("$.subscriptionId").value("subscription-2"))
                .andExpect(jsonPath("$.clientId").value("client-1"))
                .andExpect(jsonPath("$.fundId").value("fund-1"))
                .andExpect(jsonPath("$.fundName").value("Growth Fund"))
                .andExpect(jsonPath("$.clientBalance").value(500.00))
                .andExpect(jsonPath("$.subscriptionStatus").value("CANCELLED"))
                .andExpect(jsonPath("$.message").value(ResponseCode.SUBSCRIPTION_CANCELLED_SUCCESSFULLY.getCode()));
    }

    @Test
    void subscribe_shouldReturnBadRequestWhenClientIdIsBlank() throws Exception {
        mockMvc.perform(post("/fund/subscription/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "",
                                  "fundId": "fund-1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("must not be blank"));

        verify(subscribeFundUseCase, never()).execute(any());
    }

    @Test
    void subscribe_shouldReturnBadRequestWhenFundIdIsBlank() throws Exception {
        mockMvc.perform(post("/fund/subscription/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "client-1",
                                  "fundId": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("must not be blank"));

        verify(subscribeFundUseCase, never()).execute(any());
    }

    @Test
    void unsubscribe_shouldReturnBadRequestWhenFundIdIsBlank() throws Exception {
        mockMvc.perform(post("/fund/subscription/unsubscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "client-1",
                                  "fundId": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("must not be blank"));

        verify(unsubscribeFundUseCase, never()).execute(any());
    }

    @Test
    void unsubscribe_shouldReturnBadRequestWhenClientIdIsBlank() throws Exception {
        mockMvc.perform(post("/fund/subscription/unsubscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "",
                                  "fundId": "fund-1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("must not be blank"));

        verify(unsubscribeFundUseCase, never()).execute(any());
    }

    @Test
    void subscribe_shouldReturnBadRequestWhenBodyIsMissing() throws Exception {
        mockMvc.perform(post("/fund/subscription/subscribe")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body."));

        verify(subscribeFundUseCase, never()).execute(any());
    }

    @Test
    void unsubscribe_shouldReturnBadRequestWhenBodyIsMissing() throws Exception {
        mockMvc.perform(post("/fund/subscription/unsubscribe")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body."));

        verify(unsubscribeFundUseCase, never()).execute(any());
    }

    @Test
    void subscribe_shouldTranslateBusinessExceptionToBadRequest() throws Exception {
        when(subscribeFundUseCase.execute(any(SubscribeFundCommand.class)))
                .thenThrow(new BusinessException(ResponseCode.CLIENT_ALREADY_SUBSCRIBED_TO_THIS_FUND.getCode()));

        mockMvc.perform(post("/fund/subscription/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "client-1",
                                  "fundId": "fund-1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ResponseCode.CLIENT_ALREADY_SUBSCRIBED_TO_THIS_FUND.getCode()));
    }

    @Test
    void unsubscribe_shouldTranslateBusinessExceptionToBadRequest() throws Exception {
        when(unsubscribeFundUseCase.execute(any(SubscribeFundCommand.class)))
                .thenThrow(new BusinessException(ResponseCode.CLIENT_SUBSCRIPTION_NOT_FOUND.getCode()));

        mockMvc.perform(post("/fund/subscription/unsubscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clientId": "client-1",
                                  "fundId": "fund-1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ResponseCode.CLIENT_SUBSCRIPTION_NOT_FOUND.getCode()));
    }
}
