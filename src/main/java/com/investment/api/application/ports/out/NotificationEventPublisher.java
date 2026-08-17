package com.investment.api.application.ports.out;

import com.investment.api.application.result.NotificationEvent;
import com.investment.api.domain.model.Client;
import com.investment.api.domain.model.InvestmentFund;
import java.math.BigDecimal;

public interface NotificationEventPublisher {
    void publish(NotificationEvent event);
}
