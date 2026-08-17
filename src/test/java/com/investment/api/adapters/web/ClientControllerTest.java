package com.investment.api.adapters.web;

import com.investment.api.adapters.web.exception.GlobalExceptionHandler;
import com.investment.api.application.command.CreateClientCommand;
import com.investment.api.application.ports.in.CreateClientUseCase;
import com.investment.api.application.result.CreateClientResult;
import com.investment.api.domain.enums.NotificationChannel;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.exception.BusinessException;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClientController.class)
@Import(GlobalExceptionHandler.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateClientUseCase createClientUseCase;

    @Test
    void save_shouldReturnOkAndMappedResponse() throws Exception {
        when(createClientUseCase.execute(any(CreateClientCommand.class))).thenReturn(
                new CreateClientResult(
                        "client-1",
                        "Ada Lovelace",
                        "ada@example.com",
                        "3001234567",
                        new BigDecimal("2500.50"),
                        NotificationChannel.EMAIL,
                        ResponseCode.CLIENT_CREATED_SUCCESSFULLY.getCode()
                )
        );

        mockMvc.perform(post("/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Ada Lovelace",
                                  "email": "ada@example.com",
                                  "phoneNumber": "3001234567",
                                  "initialBalance": 2500.50,
                                  "notificationChannel": "EMAIL"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.clientId").value("client-1"))
                .andExpect(jsonPath("$.fullName").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.phoneNumber").value("3001234567"))
                .andExpect(jsonPath("$.initialBalance").value(2500.50))
                .andExpect(jsonPath("$.notificationChannel").value("EMAIL"))
                .andExpect(jsonPath("$.message").value(ResponseCode.CLIENT_CREATED_SUCCESSFULLY.getCode()));
    }

    @Test
    void save_shouldPassMappedCommandToUseCase() throws Exception {
        when(createClientUseCase.execute(any(CreateClientCommand.class))).thenReturn(
                new CreateClientResult(
                        "client-1",
                        "Ada Lovelace",
                        "ada@example.com",
                        "3001234567",
                        new BigDecimal("2500.50"),
                        NotificationChannel.EMAIL,
                        ResponseCode.CLIENT_CREATED_SUCCESSFULLY.getCode()
                )
        );

        mockMvc.perform(post("/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Ada Lovelace",
                                  "email": "ada@example.com",
                                  "phoneNumber": "3001234567",
                                  "initialBalance": 2500.50,
                                  "notificationChannel": "EMAIL"
                                }
                                """))
                .andExpect(status().isOk());

        verify(createClientUseCase).execute(org.mockito.ArgumentMatchers.argThat(command ->
                "Ada Lovelace".equals(command.fullName())
                        && "ada@example.com".equals(command.email())
                        && "3001234567".equals(command.phoneNumber())
                        && new BigDecimal("2500.50").compareTo(command.initialBalance()) == 0
                        && command.notificationChannel() == NotificationChannel.EMAIL
        ));
    }

    @Test
    void save_shouldReturnBadRequestWhenFullNameIsBlank() throws Exception {
        mockMvc.perform(post("/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "",
                                  "email": "ada@example.com",
                                  "phoneNumber": "3001234567",
                                  "initialBalance": 2500.50,
                                  "notificationChannel": "EMAIL"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("must not be blank"));

        verify(createClientUseCase, never()).execute(any(CreateClientCommand.class));
    }

    @Test
    void save_shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
        mockMvc.perform(post("/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Ada Lovelace",
                                  "email": "invalid-email",
                                  "phoneNumber": "3001234567",
                                  "initialBalance": 2500.50,
                                  "notificationChannel": "EMAIL"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("must be a well-formed email address"));

        verify(createClientUseCase, never()).execute(any(CreateClientCommand.class));
    }

    @Test
    void save_shouldReturnBadRequestWhenNotificationChannelIsInvalidEnum() throws Exception {
        mockMvc.perform(post("/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Ada Lovelace",
                                  "email": "ada@example.com",
                                  "phoneNumber": "3001234567",
                                  "initialBalance": 2500.50,
                                  "notificationChannel": "WHATSAPP"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for field 'notificationChannel'."));

        verify(createClientUseCase, never()).execute(any(CreateClientCommand.class));
    }

    @Test
    void save_shouldReturnBadRequestWhenNotificationChannelIsNull() throws Exception {
        mockMvc.perform(post("/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Ada Lovelace",
                                  "email": "ada@example.com",
                                  "phoneNumber": "3001234567",
                                  "initialBalance": 2500.50,
                                  "notificationChannel": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("must not be null"));

        verify(createClientUseCase, never()).execute(any(CreateClientCommand.class));
    }

    @Test
    void save_shouldTranslateBusinessExceptionToBadRequest() throws Exception {
        when(createClientUseCase.execute(any(CreateClientCommand.class)))
                .thenThrow(new BusinessException(ResponseCode.EMAIL_ALREADY_EXISTS.getCode()));

        mockMvc.perform(post("/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Ada Lovelace",
                                  "email": "ada@example.com",
                                  "phoneNumber": "3001234567",
                                  "initialBalance": 2500.50,
                                  "notificationChannel": "EMAIL"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ResponseCode.EMAIL_ALREADY_EXISTS.getCode()));
    }
}
