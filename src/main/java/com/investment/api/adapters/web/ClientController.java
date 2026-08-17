package com.investment.api.adapters.web;

import com.investment.api.adapters.web.dto.request.CreateClientRequestDTO;
import com.investment.api.adapters.web.dto.response.CreateClientResponseDTO;
import com.investment.api.adapters.web.mapper.ClientRestMapper;
import com.investment.api.application.ports.in.CreateClientUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/client")
public class ClientController {

    private final ClientRestMapper createClientRestMapper = ClientRestMapper.INSTANCE;
    private final CreateClientUseCase createClientUseCase;

    public ClientController(CreateClientUseCase createClientUseCase) {
        this.createClientUseCase = createClientUseCase;
    }

    @PostMapping
    public ResponseEntity<CreateClientResponseDTO> save(@Valid @RequestBody CreateClientRequestDTO request) {
        var result = createClientUseCase.execute(createClientRestMapper.toCommand(request));
        return ResponseEntity.ok(createClientRestMapper.toDTO(result));
    }
}
