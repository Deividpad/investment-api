package com.investment.api.application.ports.in;

import com.investment.api.application.command.SubscribeFundCommand;
import com.investment.api.application.result.UnsubscribeFundResult;

public interface UnsubscribeFundUseCase {
    UnsubscribeFundResult execute(SubscribeFundCommand command);
}
