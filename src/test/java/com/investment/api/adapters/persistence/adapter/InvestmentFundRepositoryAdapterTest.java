package com.investment.api.adapters.persistence.adapter;

import com.investment.api.adapters.persistence.document.InvestmentFundDocument;
import com.investment.api.adapters.persistence.repository.InvestmentFundMongoRepository;
import com.investment.api.domain.enums.FundCategory;
import com.investment.api.domain.model.InvestmentFund;
import java.math.BigDecimal;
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
class InvestmentFundRepositoryAdapterTest {

    @Mock
    private InvestmentFundMongoRepository repository;

    private InvestmentFundRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new InvestmentFundRepositoryAdapter(repository);
    }

    @Test
    void findById_shouldReturnMappedDomainFundWhenDocumentExists() {
        InvestmentFundDocument document = new InvestmentFundDocument();
        document.setId("fund-1");
        document.setName("Growth Fund");
        document.setMinimumAmount(new BigDecimal("100.00"));
        document.setCategory("FPV");

        when(repository.findById("fund-1")).thenReturn(Optional.of(document));

        Optional<InvestmentFund> result = adapter.findById("fund-1");

        assertTrue(result.isPresent());
        InvestmentFund fund = result.get();
        assertEquals("fund-1", fund.getId());
        assertEquals("Growth Fund", fund.getName());
        assertEquals(new BigDecimal("100.00"), fund.getMinimumAmount());
        assertEquals(FundCategory.FPV, fund.getCategory());

        verify(repository).findById("fund-1");
    }

    @Test
    void findById_shouldReturnEmptyWhenDocumentDoesNotExist() {
        when(repository.findById("fund-1")).thenReturn(Optional.empty());

        Optional<InvestmentFund> result = adapter.findById("fund-1");

        assertFalse(result.isPresent());
        verify(repository).findById("fund-1");
    }

    @Test
    void save_shouldMapDomainFundToDocumentAndBackToDomain() {
        InvestmentFund fund = new InvestmentFund();
        fund.setId("fund-1");
        fund.setName("Growth Fund");
        fund.setMinimumAmount(new BigDecimal("100.00"));
        fund.setCategory(FundCategory.FIC);

        when(repository.save(any(InvestmentFundDocument.class))).thenAnswer(invocation -> {
            InvestmentFundDocument document = invocation.getArgument(0, InvestmentFundDocument.class);
            return document;
        });

        InvestmentFund result = adapter.save(fund);

        ArgumentCaptor<InvestmentFundDocument> captor = ArgumentCaptor.forClass(InvestmentFundDocument.class);
        verify(repository).save(captor.capture());
        InvestmentFundDocument savedDocument = captor.getValue();
        assertEquals("fund-1", savedDocument.getId());
        assertEquals("Growth Fund", savedDocument.getName());
        assertEquals(new BigDecimal("100.00"), savedDocument.getMinimumAmount());
        assertEquals("FIC", savedDocument.getCategory());

        assertEquals("fund-1", result.getId());
        assertEquals("Growth Fund", result.getName());
        assertEquals(new BigDecimal("100.00"), result.getMinimumAmount());
        assertEquals(FundCategory.FIC, result.getCategory());
    }
}
