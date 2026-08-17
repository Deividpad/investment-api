package com.investment.api.application.service;

import com.investment.api.application.command.SubscribeFundCommand;
import com.investment.api.application.exceptions.ApplicationBusinessException;
import com.investment.api.application.result.NotificationEvent;
import com.investment.api.domain.exception.BusinessException;
import com.investment.api.application.result.SubscribeFundResult;
import com.investment.api.application.ports.in.SubscribeFundUseCase;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.enums.SubscriptionStatus;
import com.investment.api.domain.model.Client;
import com.investment.api.domain.model.FundSubscription;
import com.investment.api.domain.model.InvestmentFund;
import com.investment.api.domain.model.Transaction;
import com.investment.api.application.ports.out.ClientRepository;
import com.investment.api.application.ports.out.FundSubscriptionRepository;
import com.investment.api.application.ports.out.InvestmentFundRepository;
import com.investment.api.application.ports.out.NotificationEventPublisher;
import com.investment.api.application.ports.out.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class SubscribeFundService implements SubscribeFundUseCase {

    private final ClientRepository clientRepository;
    private final InvestmentFundRepository investmentFundRepository;
    private final FundSubscriptionRepository fundSubscriptionRepository;
    private final TransactionRepository transactionRepositoryPort;
    private final NotificationEventPublisher notificationEventPublisher;

    public SubscribeFundService(ClientRepository clientRepository,
                                InvestmentFundRepository investmentFundRepository,
                                FundSubscriptionRepository fundSubscriptionRepository,
                                TransactionRepository transactionRepositoryPort,
                                NotificationEventPublisher notificationEventPublisher) {
        this.clientRepository = clientRepository;
        this.investmentFundRepository = investmentFundRepository;
        this.fundSubscriptionRepository = fundSubscriptionRepository;
        this.transactionRepositoryPort = transactionRepositoryPort;
        this.notificationEventPublisher = notificationEventPublisher;
    }

    @Override
    public SubscribeFundResult execute(SubscribeFundCommand command) {
        Client client = clientRepository.findById(command.clientId())
                .orElseThrow(() -> new ApplicationBusinessException(ResponseCode.CLIENT_NOT_FOUND.getCode()));

        InvestmentFund fund = investmentFundRepository.findById(command.fundId())
                .orElseThrow(() -> new ApplicationBusinessException(ResponseCode.INVESTMENT_FUND_NOT_FOUND.getCode()));

        if (fundSubscriptionRepository.findActiveByClientIdAndFundId(command.clientId(), command.fundId()).isPresent()) {
            throw new BusinessException(ResponseCode.CLIENT_ALREADY_SUBSCRIBED_TO_THIS_FUND.getCode());
        }

        client.debit(fund.getMinimumAmount(), fund.getName());
        Client savedClient = clientRepository.save(client);

        FundSubscription subscription = new FundSubscription();
        subscription.setClientId(savedClient.getId());
        subscription.setFundId(fund.getId());
        subscription.setFundName(fund.getName());
        subscription.activate(fund.getMinimumAmount());
        FundSubscription savedSubscription = fundSubscriptionRepository.save(subscription);

        Transaction transaction = Transaction.opening(savedClient.getId(), fund.getId(), fund.getName(), fund.getMinimumAmount());
        Transaction savedTransaction = transactionRepositoryPort.save(transaction);

        sendNotification(savedClient, fund);

        return new SubscribeFundResult(
                savedTransaction.getId(),
                savedSubscription.getId(),
                savedClient.getId(),
                fund.getId(),
                fund.getName(),
                fund.getMinimumAmount(),
                savedClient.getInitialBalance(),
                SubscriptionStatus.ACTIVE,
                ResponseCode.SUBSCRIPTION_CREATED_SUCCESSFULLY.getCode()
        );
    }

    private void sendNotification(Client savedClient, InvestmentFund fund){
        NotificationEvent event = new NotificationEvent(
                savedClient.getId(),
                savedClient.getEmail(),
                savedClient.getPhoneNumber(),
                savedClient.getNotificationChannel(),
                fund.getId(),
                fund.getName(),
                fund.getMinimumAmount()
        );
        notificationEventPublisher.publish(event);

    }
}
