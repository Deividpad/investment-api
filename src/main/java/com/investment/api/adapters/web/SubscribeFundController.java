package com.investment.api.adapters.web;

import com.investment.api.adapters.web.dto.request.SubscribeFundRequestDTO;
import com.investment.api.adapters.web.dto.response.SubscribeFundResponseDTO;
import com.investment.api.adapters.web.mapper.SubscribeFundRestMapper;
import com.investment.api.application.command.SubscribeFundCommand;
import com.investment.api.application.ports.in.SubscribeFundUseCase;
import com.investment.api.application.ports.in.UnsubscribeFundUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fund/subscription")
public class SubscribeFundController {

    private final SubscribeFundRestMapper subscribeFundRestMapper = SubscribeFundRestMapper.INSTANCE;

    private final SubscribeFundUseCase subscribeFundUseCase;
    private final UnsubscribeFundUseCase unsubscribeFundUseCase;

    public SubscribeFundController(SubscribeFundUseCase subscribeFundUseCase,
                                   UnsubscribeFundUseCase unsubscribeFundUseCase) {
        this.subscribeFundUseCase = subscribeFundUseCase;
        this.unsubscribeFundUseCase = unsubscribeFundUseCase;
    }

    @PostMapping("/subscribe")
    public ResponseEntity<SubscribeFundResponseDTO> subscribe(@Valid @RequestBody SubscribeFundRequestDTO request) {
        var result = subscribeFundUseCase.execute(new SubscribeFundCommand(request.clientId(), request.fundId()));
        return ResponseEntity.ok(subscribeFundRestMapper.toDTO(result));
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<SubscribeFundResponseDTO> unsubscribe(@Valid @RequestBody SubscribeFundRequestDTO request) {
        var result = unsubscribeFundUseCase.execute(new SubscribeFundCommand(request.clientId(), request.fundId()));
        return ResponseEntity.ok(subscribeFundRestMapper.toDTO(result));
    }
}
