package com.investment.api.adapters.persistence.adapter;

import com.investment.api.adapters.persistence.document.ClientDocument;
import com.investment.api.adapters.persistence.repository.ClientMongoRepository;
import com.investment.api.domain.enums.NotificationChannel;
import com.investment.api.domain.model.Client;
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
class ClientRepositoryAdapterTest {

    @Mock
    private ClientMongoRepository repository;

    private ClientRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ClientRepositoryAdapter(repository);
    }

    @Test
    void findById_shouldReturnMappedDomainClientWhenDocumentExists() {
        ClientDocument document = new ClientDocument();
        document.setId("client-1");
        document.setFullName("Ada Lovelace");
        document.setEmail("ada@example.com");
        document.setPhoneNumber("3001234567");
        document.setInitialBalance(new BigDecimal("2500.50"));
        document.setNotificationChannel("EMAIL");

        when(repository.findById("client-1")).thenReturn(Optional.of(document));

        Optional<Client> result = adapter.findById("client-1");

        assertTrue(result.isPresent());
        Client client = result.get();
        assertEquals("client-1", client.getId());
        assertEquals("Ada Lovelace", client.getFullName());
        assertEquals("ada@example.com", client.getEmail());
        assertEquals("3001234567", client.getPhoneNumber());
        assertEquals(new BigDecimal("2500.50"), client.getInitialBalance());
        assertEquals(NotificationChannel.EMAIL, client.getNotificationChannel());

        verify(repository).findById("client-1");
    }

    @Test
    void findById_shouldReturnEmptyWhenDocumentDoesNotExist() {
        when(repository.findById("client-1")).thenReturn(Optional.empty());

        Optional<Client> result = adapter.findById("client-1");

        assertFalse(result.isPresent());
        verify(repository).findById("client-1");
    }

    @Test
    void save_shouldMapDomainClientToDocumentAndBackToDomain() {
        Client client = new Client(
                "client-1",
                "Ada Lovelace",
                "ada@example.com",
                "3001234567",
                new BigDecimal("2500.50"),
                NotificationChannel.SMS
        );

        when(repository.save(any(ClientDocument.class))).thenAnswer(invocation -> {
            ClientDocument document = invocation.getArgument(0, ClientDocument.class);
            document.setId("client-1");
            return document;
        });

        Client result = adapter.save(client);

        ArgumentCaptor<ClientDocument> captor = ArgumentCaptor.forClass(ClientDocument.class);
        verify(repository).save(captor.capture());
        ClientDocument savedDocument = captor.getValue();
        assertEquals("client-1", savedDocument.getId());
        assertEquals("Ada Lovelace", savedDocument.getFullName());
        assertEquals("ada@example.com", savedDocument.getEmail());
        assertEquals("3001234567", savedDocument.getPhoneNumber());
        assertEquals(new BigDecimal("2500.50"), savedDocument.getInitialBalance());
        assertEquals("SMS", savedDocument.getNotificationChannel());

        assertEquals("client-1", result.getId());
        assertEquals("Ada Lovelace", result.getFullName());
        assertEquals("ada@example.com", result.getEmail());
        assertEquals("3001234567", result.getPhoneNumber());
        assertEquals(new BigDecimal("2500.50"), result.getInitialBalance());
        assertEquals(NotificationChannel.SMS, result.getNotificationChannel());
    }

    @Test
    void existsByEmail_shouldDelegateToMongoRepository() {
        when(repository.existsByEmail("ada@example.com")).thenReturn(true);

        boolean exists = adapter.existsByEmail("ada@example.com");

        assertTrue(exists);
        verify(repository).existsByEmail("ada@example.com");
    }
}
