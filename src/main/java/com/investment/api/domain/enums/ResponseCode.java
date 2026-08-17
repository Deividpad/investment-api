package com.investment.api.domain.enums;

public enum ResponseCode {
    RESOURCE_NOT_FOUND("Resource not found"),
    CLIENT_NOT_FOUND("Client not found"),
    CLIENT_CREATED_SUCCESSFULLY("Client created successfully"),
    INVESTMENT_FUND_NOT_FOUND("Investment fund not found"),
    CLIENT_ALREADY_SUBSCRIBED_TO_THIS_FUND("Client already subscribed to this fund"),
    DO_NOT_HAVE_SUFFICIENT_FUNDS("You do not have sufficient funds to enroll in the fund:"),
    SUBSCRIPTION_CREATED_SUCCESSFULLY("Subscription created successfully"),
    SUBSCRIPTION_CANCELLED_SUCCESSFULLY("Subscription cancelled successfully"),
    CLIENT_SUBSCRIPTION_NOT_FOUND("There is no active subscription for this fund"),
    EMAIL_ALREADY_EXISTS("Email already exists"),



    _CLIENT_SUBSCRIPTION_NOT_FOUND("There is no active subscription for this fund");
    private final String code;

    ResponseCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

}
