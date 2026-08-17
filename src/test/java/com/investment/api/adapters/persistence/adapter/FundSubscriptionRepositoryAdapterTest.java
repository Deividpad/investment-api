package com.investment.api.adapters.persistence.adapter;

import com.investment.api.adapters.persistence.document.FundSubscriptionDocument;
import com.investment.api.adapters.persistence.repository.FundSubscriptionMongoRepository;
import com.investment.api.domain.enums.SubscriptionStatus;
import com.investment.api.domain.model.FundSubscription;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FundSubscriptionRepositoryAdapterTest {

    @Mock
    private FundSubscriptionMongoRepository repository;

    private FundSubscriptionRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new FundSubscriptionRepositoryAdapter(repository);
    }

    @Test
    void findActiveByClientIdAndFundId_shouldReturnMappedDomainSubscriptionWhenActiveDocumentExists() {
        FundSubscriptionDocument document = new FundSubscriptionDocument();
        document.setId("subscription-1");
        document.setClientId("client-1");
        document.setFundId("fund-1");
        document.setFundName("Growth Fund");
        document.setInvestedAmount(new BigDecimal("100.00"));
        document.setSubscribedAt(Instant.parse("2026-08-17T10:00:00Z"));
        document.setCancelledAt(null);
        document.setStatus(SubscriptionStatus.ACTIVE);

        when(repository.findByClientIdAndFundIdAndStatus("client-1", "fund-1", SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(document));

        Optional<FundSubscription> result = adapter.findActiveByClientIdAndFundId("client-1", "fund-1");

        assertTrue(result.isPresent());
        FundSubscription subscription = result.get();
        assertEquals("subscription-1", subscription.getId());
        assertEquals("client-1", subscription.getClientId());
        assertEquals("fund-1", subscription.getFundId());
        assertEquals("Growth Fund", subscription.getFundName());
        assertEquals(new BigDecimal("100.00"), subscription.getInvestedAmount());
        assertEquals(Instant.parse("2026-08-17T10:00:00Z"), subscription.getSubscribedAt());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());

        verify(repository).findByClientIdAndFundIdAndStatus("client-1", "fund-1", SubscriptionStatus.ACTIVE);
    }

    @Test
    void findActiveByClientIdAndFundId_shouldReturnEmptyWhenNoActiveSubscriptionExists() {
        when(repository.findByClientIdAndFundIdAndStatus("client-1", "fund-1", SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.empty());

        Optional<FundSubscription> result = adapter.findActiveByClientIdAndFundId("client-1", "fund-1");

        assertFalse(result.isPresent());
        verify(repository).findByClientIdAndFundIdAndStatus("client-1", "fund-1", SubscriptionStatus.ACTIVE);
    }

    @Test
    void findByClientIdOrderBySubscribedAtDesc_shouldReturnMappedSubscriptionsInRepositoryOrder() {
        FundSubscriptionDocument first = new FundSubscriptionDocument();
        first.setId("subscription-2");
        first.setClientId("client-1");
        first.setFundId("fund-2");
        first.setFundName("Income Fund");
        first.setInvestedAmount(new BigDecimal("250.00"));
        first.setSubscribedAt(Instant.parse("2026-08-17T11:00:00Z"));
        first.setStatus(SubscriptionStatus.CANCELLED);

        FundSubscriptionDocument second = new FundSubscriptionDocument();
        second.setId("subscription-1");
        second.setClientId("client-1");
        second.setFundId("fund-1");
        second.setFundName("Growth Fund");
        second.setInvestedAmount(new BigDecimal("100.00"));
        second.setSubscribedAt(Instant.parse("2026-08-17T10:00:00Z"));
        second.setStatus(SubscriptionStatus.ACTIVE);

        when(repository.findByClientIdOrderBySubscribedAtDesc("client-1")).thenReturn(List.of(first, second));

        List<FundSubscription> result = adapter.findByClientIdOrderBySubscribedAtDesc("client-1");

        assertEquals(2, result.size());
        assertEquals("subscription-2", result.get(0).getId());
        assertEquals("fund-2", result.get(0).getFundId());
        assertEquals(SubscriptionStatus.CANCELLED, result.get(0).getStatus());
        assertEquals("subscription-1", result.get(1).getId());
        assertEquals("fund-1", result.get(1).getFundId());
        assertEquals(SubscriptionStatus.ACTIVE, result.get(1).getStatus());

        verify(repository).findByClientIdOrderBySubscribedAtDesc("client-1");
    }

    @Test
    void findByClientIdOrderBySubscribedAtDesc_shouldReturnEmptyListWhenNoSubscriptionsExist() {
        when(repository.findByClientIdOrderBySubscribedAtDesc("client-1")).thenReturn(List.of());

        List<FundSubscription> result = adapter.findByClientIdOrderBySubscribedAtDesc("client-1");

        assertTrue(result.isEmpty());
        verify(repository).findByClientIdOrderBySubscribedAtDesc("client-1");
    }

    @Test
    void save_shouldMapDomainSubscriptionToDocumentAndBackToDomain() {
        FundSubscription subscription = new FundSubscription();
        subscription.setId("subscription-1");
        subscription.setClientId("client-1");
        subscription.setFundId("fund-1");
        subscription.setFundName("Growth Fund");
        subscription.setInvestedAmount(new BigDecimal("100.00"));
        subscription.setSubscribedAt(Instant.parse("2026-08-17T10:00:00Z"));
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        when(repository.save(any(FundSubscriptionDocument.class))).thenAnswer(invocation -> {
            FundSubscriptionDocument document = invocation.getArgument(0, FundSubscriptionDocument.class);
            document.setId("subscription-1");
            return document;
        });

        FundSubscription result = adapter.save(subscription);

        ArgumentCaptor<FundSubscriptionDocument> captor = ArgumentCaptor.forClass(FundSubscriptionDocument.class);
        verify(repository).save(captor.capture());
        FundSubscriptionDocument savedDocument = captor.getValue();
        assertEquals("subscription-1", savedDocument.getId());
        assertEquals("client-1", savedDocument.getClientId());
        assertEquals("fund-1", savedDocument.getFundId());
        assertEquals("Growth Fund", savedDocument.getFundName());
        assertEquals(new BigDecimal("100.00"), savedDocument.getInvestedAmount());
        assertEquals(Instant.parse("2026-08-17T10:00:00Z"), savedDocument.getSubscribedAt());
        assertEquals(SubscriptionStatus.ACTIVE, savedDocument.getStatus());

        assertEquals("subscription-1", result.getId());
        assertEquals("client-1", result.getClientId());
        assertEquals("fund-1", result.getFundId());
        assertEquals("Growth Fund", result.getFundName());
        assertEquals(new BigDecimal("100.00"), result.getInvestedAmount());
        assertEquals(Instant.parse("2026-08-17T10:00:00Z"), result.getSubscribedAt());
        assertEquals(SubscriptionStatus.ACTIVE, result.getStatus());
    }
}
