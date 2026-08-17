package com.investment.api.application.service;

import com.investment.api.application.command.SubscribeFundCommand;
import com.investment.api.application.ports.in.UnsubscribeFundUseCase;
import com.investment.api.application.result.UnsubscribeFundResult;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.enums.SubscriptionStatus;
import com.investment.api.application.exceptions.ApplicationBusinessException;
import com.investment.api.domain.model.Client;
import com.investment.api.domain.model.FundSubscription;
import com.investment.api.domain.model.InvestmentFund;
import com.investment.api.domain.model.Transaction;
import com.investment.api.application.ports.out.ClientRepository;
import com.investment.api.application.ports.out.FundSubscriptionRepository;
import com.investment.api.application.ports.out.InvestmentFundRepository;
import com.investment.api.application.ports.out.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class UnsubscribeFundService implements UnsubscribeFundUseCase {

    private final ClientRepository clientRepository;
    private final InvestmentFundRepository investmentFundRepository;
    private final FundSubscriptionRepository fundSubscriptionRepositoryPort;
    private final TransactionRepository transactionRepositoryPort;

    public UnsubscribeFundService(ClientRepository clientRepository,
                                  InvestmentFundRepository investmentFundRepository,
                                  FundSubscriptionRepository fundSubscriptionRepositoryPort,
                                  TransactionRepository transactionRepositoryPort) {
        this.clientRepository = clientRepository;
        this.investmentFundRepository = investmentFundRepository;
        this.fundSubscriptionRepositoryPort = fundSubscriptionRepositoryPort;
        this.transactionRepositoryPort = transactionRepositoryPort;
    }

    @Override
    public UnsubscribeFundResult execute(SubscribeFundCommand command) {
        Client client = clientRepository.findById(command.clientId())
                .orElseThrow(() -> new ApplicationBusinessException(ResponseCode.CLIENT_NOT_FOUND.getCode()));

        InvestmentFund fund = investmentFundRepository.findById(command.fundId())
                .orElseThrow(() -> new ApplicationBusinessException(ResponseCode.INVESTMENT_FUND_NOT_FOUND.getCode()));

        FundSubscription subscription = fundSubscriptionRepositoryPort.findActiveByClientIdAndFundId(command.clientId(), command.fundId())
                .orElseThrow(() -> new ApplicationBusinessException(ResponseCode.CLIENT_SUBSCRIPTION_NOT_FOUND.getCode()));

        client.credit(subscription.getInvestedAmount());
        Client savedClient = clientRepository.save(client);

        subscription.cancel();
        FundSubscription savedSubscription = fundSubscriptionRepositoryPort.save(subscription);

        Transaction transaction = Transaction.cancellation(savedClient.getId(), fund.getId(), fund.getName(), subscription.getInvestedAmount());
        Transaction savedTransaction = transactionRepositoryPort.save(transaction);

        return new UnsubscribeFundResult(
                savedTransaction.getId(),
                savedSubscription.getId(),
                savedClient.getId(),
                fund.getId(),
                fund.getName(),
                savedClient.getInitialBalance(),
                SubscriptionStatus.CANCELLED,
                ResponseCode.SUBSCRIPTION_CANCELLED_SUCCESSFULLY.getCode()
        );
    }
}
