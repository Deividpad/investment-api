package com.investment.api.application.ports.in;

import com.investment.api.application.result.TransactionHistoryResult;

import java.util.List;

public interface TransactionHistoryUseCase {
    List<TransactionHistoryResult> execute(String clientId);
}
