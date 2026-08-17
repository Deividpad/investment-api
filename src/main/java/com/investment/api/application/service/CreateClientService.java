package com.investment.api.application.service;

import com.investment.api.application.command.CreateClientCommand;
import com.investment.api.domain.exception.BusinessException;
import com.investment.api.application.ports.in.CreateClientUseCase;
import com.investment.api.application.ports.out.ClientRepository;
import com.investment.api.application.result.CreateClientResult;
import com.investment.api.domain.enums.ResponseCode;
import com.investment.api.domain.model.Client;
import org.springframework.stereotype.Service;

@Service
public class CreateClientService implements CreateClientUseCase {

    private final ClientRepository clientRepository;

    public CreateClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public CreateClientResult execute(CreateClientCommand command) {
        if (clientRepository.existsByEmail(command.email())) {
            throw new BusinessException(ResponseCode.EMAIL_ALREADY_EXISTS.getCode());
        }

        Client client = new Client();
        client.setFullName(command.fullName());
        client.setEmail(command.email());
        client.setPhoneNumber(command.phoneNumber());
        client.setInitialBalance(command.initialBalance());
        client.setNotificationChannel(command.notificationChannel());

        Client savedClient = clientRepository.save(client);


        return new CreateClientResult(
                savedClient.getId(),
                savedClient.getFullName(),
                savedClient.getEmail(),
                savedClient.getPhoneNumber(),
                savedClient.getInitialBalance(),
                savedClient.getNotificationChannel(),
                ResponseCode.CLIENT_CREATED_SUCCESSFULLY.getCode()
        );
    }
}
