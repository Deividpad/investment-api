package com.investment.api.application.service;

import com.investment.api.application.command.SubscribeFundCommand;
import com.investment.api.application.exceptions.ApplicationBusinessException;
import com.investment.api.application.ports.out.ClientRepository;
import com.investment.api.application.ports.out.FundSubscriptionRepository;
import com.investment.api.application.ports.out.InvestmentFundRepository;
import com.investment.api.application.ports.out.NotificationEventPublisher;
import com.investment.api.application.ports.out.TransactionRepository;
import com.investment.api.application.result.NotificationEvent;
import com.investment.api.application.result.SubscribeFundResult;
import com.investment.api.domain.enums.BusinessCode;
import com.investment.api.domain.enums.NotificationChannel;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.enums.SubscriptionStatus;
import com.investment.api.domain.exception.BusinessException;
import com.investment.api.domain.model.Client;
import com.investment.api.domain.model.FundSubscription;
import com.investment.api.domain.model.InvestmentFund;
import com.investment.api.domain.model.Transaction;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscribeFundServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private InvestmentFundRepository investmentFundRepository;

    @Mock
    private FundSubscriptionRepository fundSubscriptionRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationEventPublisher notificationEventPublisher;

    private SubscribeFundService service;

    @BeforeEach
    void setUp() {
        service = new SubscribeFundService(
                clientRepository,
                investmentFundRepository,
                fundSubscriptionRepository,
                transactionRepository,
                notificationEventPublisher
        );
    }

    @Test
    void execute_shouldCreateSubscriptionTransactionAndNotification() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("500.00"), NotificationChannel.EMAIL);
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");
        fund.setMinimumAmount(new BigDecimal("100.00"));

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.of(fund));
        when(fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()))
                .thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0, Client.class));
        when(fundSubscriptionRepository.save(any(FundSubscription.class))).thenAnswer(invocation -> {
            FundSubscription subscription = invocation.getArgument(0, FundSubscription.class);
            subscription.setId("subscription-1");
            return subscription;
        });
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0, Transaction.class);
            transaction.setId("transaction-1");
            return transaction;
        });

        SubscribeFundResult result = service.execute(command);

        assertEquals("transaction-1", result.transactionId());
        assertEquals("subscription-1", result.subscriptionId());
        assertEquals("client-1", result.clientId());
        assertEquals("fund-1", result.fundId());
        assertEquals("Growth Fund", result.fundName());
        assertEquals(new BigDecimal("100.00"), result.investedAmount());
        assertEquals(new BigDecimal("400.00"), result.clientBalance());
        assertEquals(SubscriptionStatus.ACTIVE, result.subscriptionStatus());
        assertEquals(ResponseCode.SUBSCRIPTION_CREATED_SUCCESSFULLY.getCode(), result.message());

        ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(clientCaptor.capture());
        assertEquals(new BigDecimal("400.00"), clientCaptor.getValue().getInitialBalance());

        ArgumentCaptor<FundSubscription> subscriptionCaptor = ArgumentCaptor.forClass(FundSubscription.class);
        verify(fundSubscriptionRepository).save(subscriptionCaptor.capture());
        FundSubscription savedSubscription = subscriptionCaptor.getValue();
        assertEquals("client-1", savedSubscription.getClientId());
        assertEquals("fund-1", savedSubscription.getFundId());
        assertEquals("Growth Fund", savedSubscription.getFundName());
        assertEquals(new BigDecimal("100.00"), savedSubscription.getInvestedAmount());
        assertEquals(SubscriptionStatus.ACTIVE, savedSubscription.getStatus());
        assertNotNull(savedSubscription.getSubscribedAt());
        assertNull(savedSubscription.getCancelledAt());

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction savedTransaction = transactionCaptor.getValue();
        assertEquals("client-1", savedTransaction.getClientId());
        assertEquals("fund-1", savedTransaction.getFundId());
        assertEquals("Growth Fund", savedTransaction.getFundName());
        assertEquals(com.investment.api.domain.enums.TransactionType.OPENING, savedTransaction.getType());
        assertEquals(new BigDecimal("100.00"), savedTransaction.getAmount());
        assertEquals(BusinessCode.FUND_SUBSCRIPTION_OPENED.getCode(), savedTransaction.getDetails());
        assertNotNull(savedTransaction.getCreatedAt());

        ArgumentCaptor<NotificationEvent> eventCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(notificationEventPublisher).publish(eventCaptor.capture());
        NotificationEvent event = eventCaptor.getValue();
        assertEquals("client-1", event.clientId());
        assertEquals("ada@example.com", event.clientEmail());
        assertEquals("3001234567", event.clientPhone());
        assertEquals(NotificationChannel.EMAIL, event.notificationChannel());
        assertEquals("fund-1", event.fundId());
        assertEquals("Growth Fund", event.fundName());
        assertEquals(new BigDecimal("100.00"), event.amount());
    }

    @Test
    void execute_shouldThrowWhenClientDoesNotExist() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.empty());

        ApplicationBusinessException exception = assertThrows(ApplicationBusinessException.class,
                () -> service.execute(command));

        assertEquals(ResponseCode.CLIENT_NOT_FOUND.getCode(), exception.getMessage());
        verify(clientRepository).findById(command.clientId());
        verifyNoInteractions(investmentFundRepository, fundSubscriptionRepository, transactionRepository,
                notificationEventPublisher);
    }

    @Test
    void execute_shouldThrowWhenFundDoesNotExist() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("500.00"), null);

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.empty());

        ApplicationBusinessException exception = assertThrows(ApplicationBusinessException.class,
                () -> service.execute(command));

        assertEquals(ResponseCode.INVESTMENT_FUND_NOT_FOUND.getCode(), exception.getMessage());
        verify(clientRepository).findById(command.clientId());
        verify(investmentFundRepository).findById(command.fundId());
        verifyNoInteractions(fundSubscriptionRepository, transactionRepository, notificationEventPublisher);
    }

    @Test
    void execute_shouldThrowWhenClientAlreadySubscribed() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("500.00"), null);
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");
        fund.setMinimumAmount(new BigDecimal("100.00"));
        FundSubscription activeSubscription = new FundSubscription();
        activeSubscription.setId("subscription-1");

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.of(fund));
        when(fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()))
                .thenReturn(Optional.of(activeSubscription));

        BusinessException exception = assertThrows(BusinessException.class, () -> service.execute(command));

        assertEquals(ResponseCode.CLIENT_ALREADY_SUBSCRIBED_TO_THIS_FUND.getCode(), exception.getMessage());
        assertEquals(new BigDecimal("500.00"), client.getInitialBalance());
        verify(clientRepository).findById(command.clientId());
        verify(investmentFundRepository).findById(command.fundId());
        verify(fundSubscriptionRepository).findActiveByClientIdAndFundId(command.clientId(), command.fundId());
        verify(clientRepository, never()).save(any(Client.class));
        verifyNoInteractions(transactionRepository, notificationEventPublisher);
    }

    @Test
    void execute_shouldThrowWhenClientHasInsufficientFunds() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("50.00"), null);
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");
        fund.setMinimumAmount(new BigDecimal("100.00"));

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.of(fund));
        when(fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()))
                .thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () -> service.execute(command));

        assertEquals(ResponseCode.DO_NOT_HAVE_SUFFICIENT_FUNDS.getCode() + " Growth Fund", exception.getMessage());
        assertEquals(new BigDecimal("50.00"), client.getInitialBalance());
        verify(clientRepository).findById(command.clientId());
        verify(investmentFundRepository).findById(command.fundId());
        verify(fundSubscriptionRepository).findActiveByClientIdAndFundId(command.clientId(), command.fundId());
        verify(clientRepository, never()).save(any(Client.class));
        verify(fundSubscriptionRepository, never()).save(any(FundSubscription.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
        verifyNoInteractions(notificationEventPublisher);
    }

    @Test
    void execute_shouldAllowExactMinimumBalance() {
        SubscribeFundCommand command = new SubscribeFundCommand("client-1", "fund-1");

        Client client = new Client("client-1", "Ada Lovelace", "ada@example.com", "3001234567",
                new BigDecimal("100.00"), NotificationChannel.EMAIL);
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");
        fund.setMinimumAmount(new BigDecimal("100.00"));

        when(clientRepository.findById(command.clientId())).thenReturn(Optional.of(client));
        when(investmentFundRepository.findById(command.fundId())).thenReturn(Optional.of(fund));
        when(fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()))
                .thenReturn(Optional.empty());
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0, Client.class));
        when(fundSubscriptionRepository.save(any(FundSubscription.class))).thenAnswer(invocation -> invocation.getArgument(0, FundSubscription.class));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0, Transaction.class));

        SubscribeFundResult result = service.execute(command);

        assertEquals(new BigDecimal("0.00"), result.clientBalance());
        assertEquals(SubscriptionStatus.ACTIVE, result.subscriptionStatus());
        ArgumentCaptor<NotificationEvent> eventCaptor = ArgumentCaptor.forClass(NotificationEvent.class);
        verify(notificationEventPublisher).publish(eventCaptor.capture());
        NotificationEvent event = eventCaptor.getValue();
        assertEquals("client-1", event.clientId());
        assertEquals("ada@example.com", event.clientEmail());
        assertEquals("3001234567", event.clientPhone());
        assertEquals(NotificationChannel.EMAIL, event.notificationChannel());
        assertEquals("fund-1", event.fundId());
        assertEquals("Growth Fund", event.fundName());
        assertEquals(new BigDecimal("100.00"), event.amount());
    }
}
