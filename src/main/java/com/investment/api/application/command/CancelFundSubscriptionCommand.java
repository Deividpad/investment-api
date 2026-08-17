package com.investment.api.application.command;

public record CancelFundSubscriptionCommand(String clientId, String fundId) {
}
