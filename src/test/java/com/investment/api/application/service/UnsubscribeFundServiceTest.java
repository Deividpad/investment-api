package com.investment.api.application.service;

import com.investment.api.application.command.SubscribeFundCommand;
import com.investment.api.application.exceptions.ApplicationBusinessException;
import com.investment.api.application.ports.out.ClientRepository;
import com.investment.api.application.ports.out.FundSubscriptionRepository;
import com.investment.api.application.ports.out.InvestmentFundRepository;
import com.investment.api.application.ports.out.TransactionRepository;
import com.investment.api.application.result.UnsubscribeFundResult;
import com.investment.api.domain.enums.BusinessCode;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.enums.SubscriptionStatus;
import com.investment.api.domain.enums.TransactionType;
import com.investment.api.domain.model.Client;
import com.investment.api.domain.model.FundSubscription;
import com.investment.api.domain.model.InvestmentFund;
import com.investment.api.domain.model.Transaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnsubscribeFundServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private InvestmentFundRepository investmentFundRepository;

    @Mock
    private FundSubscriptionRepository fundSubscriptionRepository;

    @Mock
    private TransactionRepository transactionRepository;

    private UnsubscribeFundService service;

    @BeforeEach
    void setUp() {
        service = new UnsubscribeFundService(
                clientRepository,
                investmentFundRepository,
                fundSubscriptionRepository,
                transactionRepository
        );
    }

    @Test
    void execute_shouldCancelSubscriptionRestoreBalanceAndCreateTransaction() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("400.00"), null);
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");
        fund.setMinimumAmount(new BigDecimal("100.00"));
        FundSubscription subscription = new FundSubscription();
        subscription.setId("subscription-1");
        subscription.setClientId("client-1");
        subscription.setFundId("fund-1");
        subscription.setFundName("Growth Fund");
        subscription.setInvestedAmount(new BigDecimal("100.00"));
        subscription.setSubscribedAt(Instant.parse("2026-08-17T10:00:00Z"));
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.of(fund));
        when(fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()))
                .thenReturn(Optional.of(subscription));
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0, Client.class));
        when(fundSubscriptionRepository.save(any(FundSubscription.class))).thenAnswer(invocation -> invocation.getArgument(0, FundSubscription.class));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0, Transaction.class);
            transaction.setId("transaction-1");
            return transaction;
        });

        UnsubscribeFundResult result = service.execute(command);

        assertEquals("transaction-1", result.transactionId());
        assertEquals("subscription-1", result.subscriptionId());
        assertEquals("client-1", result.clientId());
        assertEquals("fund-1", result.fundId());
        assertEquals("Growth Fund", result.fundName());
        assertEquals(new BigDecimal("500.00"), result.clientBalance());
        assertEquals(SubscriptionStatus.CANCELLED, result.subscriptionStatus());
        assertEquals(ResponseCode.SUBSCRIPTION_CANCELLED_SUCCESSFULLY.getCode(), result.message());

        ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(clientCaptor.capture());
        assertEquals(new BigDecimal("500.00"), clientCaptor.getValue().getInitialBalance());

        ArgumentCaptor<FundSubscription> subscriptionCaptor = ArgumentCaptor.forClass(FundSubscription.class);
        verify(fundSubscriptionRepository).save(subscriptionCaptor.capture());
        FundSubscription savedSubscription = subscriptionCaptor.getValue();
        assertEquals(SubscriptionStatus.CANCELLED, savedSubscription.getStatus());
        assertNotNull(savedSubscription.getCancelledAt());
        assertEquals(new BigDecimal("100.00"), savedSubscription.getInvestedAmount());

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction savedTransaction = transactionCaptor.getValue();
        assertEquals("client-1", savedTransaction.getClientId());
        assertEquals("fund-1", savedTransaction.getFundId());
        assertEquals("Growth Fund", savedTransaction.getFundName());
        assertEquals(TransactionType.CANCELLATION, savedTransaction.getType());
        assertEquals(new BigDecimal("100.00"), savedTransaction.getAmount());
        assertEquals(BusinessCode.FUND_SUBSCRIPTION_CANCELLED.getCode(), savedTransaction.getDetails());
        assertNotNull(savedTransaction.getCreatedAt());
    }

    @Test
    void execute_shouldRestoreZeroWhenClientBalanceIsNull() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                null, null);
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");
        FundSubscription subscription = new FundSubscription();
        subscription.setId("subscription-1");
        subscription.setInvestedAmount(new BigDecimal("75.00"));
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.of(fund));
        when(fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()))
                .thenReturn(Optional.of(subscription));
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0, Client.class));
        when(fundSubscriptionRepository.save(any(FundSubscription.class))).thenAnswer(invocation -> invocation.getArgument(0, FundSubscription.class));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0, Transaction.class));

        UnsubscribeFundResult result = service.execute(command);

        assertEquals(new BigDecimal("75.00"), result.clientBalance());
    }

    @Test
    void execute_shouldThrowWhenClientDoesNotExist() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.empty());

        ApplicationBusinessException exception = assertThrows(ApplicationBusinessException.class,
                () -> service.execute(command));

        assertEquals(ResponseCode.CLIENT_NOT_FOUND.getCode(), exception.getMessage());
        verify(clientRepository).findById(command.clientId());
        verifyNoInteractions(investmentFundRepository, fundSubscriptionRepository, transactionRepository);
    }

    @Test
    void execute_shouldThrowWhenFundDoesNotExist() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("400.00"), null);

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.empty());

        ApplicationBusinessException exception = assertThrows(ApplicationBusinessException.class,
                () -> service.execute(command));

        assertEquals(ResponseCode.INVESTMENT_FUND_NOT_FOUND.getCode(), exception.getMessage());
        verify(clientRepository).findById(command.clientId());
        verify(investmentFundRepository).findById(command.fundId());
        verifyNoInteractions(fundSubscriptionRepository, transactionRepository);
    }

    @Test
    void execute_shouldThrowWhenNoActiveSubscriptionExists() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("400.00"), null);
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.of(fund));
        when(fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()))
                .thenReturn(Optional.empty());

        ApplicationBusinessException exception = assertThrows(ApplicationBusinessException.class,
                () -> service.execute(command));

        assertEquals(ResponseCode.CLIENT_SUBSCRIPTION_NOT_FOUND.getCode(), exception.getMessage());
        verify(clientRepository).findById(command.clientId());
        verify(investmentFundRepository).findById(command.fundId());
        verify(fundSubscriptionRepository).findActiveByClientIdAndFundId(command.clientId(), command.fundId());
        verify(clientRepository, never()).save(any(Client.class));
        verify(fundSubscriptionRepository, never()).save(any(FundSubscription.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void execute_shouldAllowNullInvestedAmountInSubscription() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("400.00"), null);
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");
        FundSubscription subscription = new FundSubscription();
        subscription.setId("subscription-1");
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.of(fund));
        when(fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()))
                .thenReturn(Optional.of(subscription));

        assertThrows(NullPointerException.class, () -> service.execute(command));

        verify(clientRepository).findById(command.clientId());
        verify(investmentFundRepository).findById(command.fundId());
        verify(fundSubscriptionRepository).findActiveByClientIdAndFundId(command.clientId(), command.fundId());
        verify(clientRepository, never()).save(any(Client.class));
        verify(fundSubscriptionRepository, never()).save(any(FundSubscription.class));
        verifyNoInteractions(transactionRepository);
    }
}
