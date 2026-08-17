package com.investment.api.domain.enums;

public enum BusinessCode {
    FUND_SUBSCRIPTION_OPENED("Fund subscription opened"),
    FUND_SUBSCRIPTION_CANCELLED("Fund subscription cancelled"),

    _CLIENT_SUBSCRIPTION_NOT_FOUND("There is no active subscription for this fund");
    private final String code;

    BusinessCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

}
