package com.investment.api.application.ports.in;

import com.investment.api.application.command.CreateClientCommand;
import com.investment.api.application.result.CreateClientResult;

public interface CreateClientUseCase {

    CreateClientResult execute(CreateClientCommand command);
}
