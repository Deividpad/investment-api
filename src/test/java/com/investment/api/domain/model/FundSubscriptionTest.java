package com.investment.api.domain.model;

import com.investment.api.domain.enums.SubscriptionStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FundSubscriptionTest {

    @Test
    void activate_shouldSetActiveStateAndInvestedAmount() {
        FundSubscription subscription = new FundSubscription();

        subscription.activate(new BigDecimal("250.00"));

        assertEquals(new BigDecimal("250.00"), subscription.getInvestedAmount());
        assertNotNull(subscription.getSubscribedAt());
        assertNull(subscription.getCancelledAt());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        assertTrue(subscription.isActive());
    }

    @Test
    void activate_shouldOverwritePreviousCancelledState() {
        FundSubscription subscription = new FundSubscription();
        subscription.setCancelledAt(java.time.Instant.now());
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setInvestedAmount(new BigDecimal("10.00"));

        subscription.activate(new BigDecimal("300.00"));

        assertEquals(new BigDecimal("300.00"), subscription.getInvestedAmount());
        assertNotNull(subscription.getSubscribedAt());
        assertNull(subscription.getCancelledAt());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        assertTrue(subscription.isActive());
    }

    @Test
    void activate_shouldAllowNullInvestedAmount() {
        FundSubscription subscription = new FundSubscription();

        subscription.activate(null);

        assertNull(subscription.getInvestedAmount());
        assertNotNull(subscription.getSubscribedAt());
        assertNull(subscription.getCancelledAt());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        assertTrue(subscription.isActive());
    }

    @Test
    void cancel_shouldSetCancelledState() {
        FundSubscription subscription = new FundSubscription();
        subscription.activate(new BigDecimal("250.00"));

        subscription.cancel();

        assertEquals(new BigDecimal("250.00"), subscription.getInvestedAmount());
        assertNotNull(subscription.getSubscribedAt());
        assertNotNull(subscription.getCancelledAt());
        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
        assertFalse(subscription.isActive());
    }

    @Test
    void cancel_shouldWorkEvenWhenSubscriptionWasNeverActivated() {
        FundSubscription subscription = new FundSubscription();

        subscription.cancel();

        assertNull(subscription.getInvestedAmount());
        assertNull(subscription.getSubscribedAt());
        assertNotNull(subscription.getCancelledAt());
        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
        assertFalse(subscription.isActive());
    }

    @Test
    void isActive_shouldBeFalseWhenStatusIsNullOrCancelled() {
        FundSubscription subscription = new FundSubscription();

        assertFalse(subscription.isActive());

        subscription.setStatus(SubscriptionStatus.CANCELLED);

        assertFalse(subscription.isActive());
    }

    @Test
    void setterGetters_shouldStoreIdentityFields() {
        FundSubscription subscription = new FundSubscription();

        subscription.setId("subscription-1");
        subscription.setClientId("client-1");
        subscription.setFundId("fund-1");
        subscription.setFundName("Growth Fund");

        assertEquals("subscription-1", subscription.getId());
        assertEquals("client-1", subscription.getClientId());
        assertEquals("fund-1", subscription.getFundId());
        assertEquals("Growth Fund", subscription.getFundName());
    }
}
