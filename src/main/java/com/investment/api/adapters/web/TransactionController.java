package com.investment.api.adapters.web;

import com.investment.api.adapters.web.dto.response.TransactionHistoryResponseDTO;
import com.investment.api.adapters.web.mapper.TransactionHistoryRestMapper;
import com.investment.api.application.ports.in.TransactionHistoryUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transaction")
public class TransactionController {

    private final TransactionHistoryRestMapper mapper = TransactionHistoryRestMapper.INSTANCE;

    private final TransactionHistoryUseCase transactionHistoryUseCase;

    public TransactionController(TransactionHistoryUseCase transactionHistoryUseCase) {
        this.transactionHistoryUseCase = transactionHistoryUseCase;
    }

    @GetMapping("/{clientId}/transactions")
    public ResponseEntity<List<TransactionHistoryResponseDTO>> history(@PathVariable String clientId) {
        return ResponseEntity.ok(mapper.toListDTO(transactionHistoryUseCase.execute(clientId)));
    }
}
