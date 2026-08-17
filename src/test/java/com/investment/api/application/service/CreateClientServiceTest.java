package com.investment.api.application.service;

import com.investment.api.application.command.CreateClientCommand;
import com.investment.api.application.ports.out.ClientRepository;
import com.investment.api.application.result.CreateClientResult;
import com.investment.api.domain.enums.NotificationChannel;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.exception.BusinessException;
import com.investment.api.domain.model.Client;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    private CreateClientService service;

    @BeforeEach
    void setUp() {
        service = new CreateClientService(clientRepository);
    }

    @Test
    void execute_shouldCreateClientAndReturnSavedResult() {
        CreateClientCommand command = new CreateClientCommand(
                "Ada Lovelace",
                "ada@example.com",
                "3001234567",
                new BigDecimal("2500.50"),
                NotificationChannel.EMAIL
        );

        when(clientRepository.existsByEmail(command.email())).thenReturn(false);

        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> {
            Client client = invocation.getArgument(0, Client.class);
            client.setId("client-123");
            return client;
        });

        CreateClientResult result = service.execute(command);

        verify(clientRepository).existsByEmail(command.email());
        ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(clientCaptor.capture());

        Client savedClient = clientCaptor.getValue();
        assertEquals("Ada Lovelace", savedClient.getFullName());
        assertEquals("ada@example.com", savedClient.getEmail());
        assertEquals("3001234567", savedClient.getPhoneNumber());
        assertEquals(new BigDecimal("2500.50"), savedClient.getInitialBalance());
        assertEquals(NotificationChannel.EMAIL, savedClient.getNotificationChannel());

        assertEquals("client-123", result.clientId());
        assertEquals("Ada Lovelace", result.fullName());
        assertEquals("ada@example.com", result.email());
        assertEquals("3001234567", result.phoneNumber());
        assertEquals(new BigDecimal("2500.50"), result.initialBalance());
        assertEquals(NotificationChannel.EMAIL, result.notificationChannel());
        assertEquals(ResponseCode.CLIENT_CREATED_SUCCESSFULLY.getCode(), result.message());
    }

    @Test
    void execute_shouldThrowWhenEmailAlreadyExists() {
        CreateClientCommand command = new CreateClientCommand(
                "Ada Lovelace",
                "ada@example.com",
                "3001234567",
                new BigDecimal("2500.50"),
                NotificationChannel.EMAIL
        );

        when(clientRepository.existsByEmail(command.email())).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> service.execute(command));

        assertEquals(ResponseCode.EMAIL_ALREADY_EXISTS.getCode(), exception.getMessage());
        verify(clientRepository).existsByEmail(command.email());
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void execute_shouldAllowZeroInitialBalance() {
        CreateClientCommand command = new CreateClientCommand(
                "Ada Lovelace",
                "ada@example.com",
                "3001234567",
                BigDecimal.ZERO,
                NotificationChannel.SMS
        );

        when(clientRepository.existsByEmail(command.email())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> {
            Client client = invocation.getArgument(0, Client.class);
            client.setId("client-456");
            return client;
        });

        CreateClientResult result = service.execute(command);

        assertEquals(BigDecimal.ZERO, result.initialBalance());
        assertEquals("client-456", result.clientId());
        verify(clientRepository).save(any(Client.class));
    }
}
