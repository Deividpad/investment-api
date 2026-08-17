package com.investment.api.application.ports.in;

import com.investment.api.application.command.SubscribeFundCommand;
import com.investment.api.application.result.SubscribeFundResult;

public interface SubscribeFundUseCase {
    SubscribeFundResult execute(SubscribeFundCommand command);
}
