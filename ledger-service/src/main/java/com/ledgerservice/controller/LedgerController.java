package com.ledgerservice.controller;

import com.ledgerservice.DTOs.ApiResponse;
import com.ledgerservice.DTOs.request.CreateWalletRequest;
import com.ledgerservice.DTOs.request.TransferRequest;
import com.ledgerservice.DTOs.response.TransferResponse;
import com.ledgerservice.entity.Wallet;
import com.ledgerservice.service.LedgerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService){
        this.ledgerService = ledgerService;
    }

    @PostMapping("/wallets")
    public ResponseEntity<ApiResponse<Wallet>> createWallet(@Valid @RequestBody CreateWalletRequest request){
        Wallet wallet = ledgerService.createWallet(request);

        ApiResponse<Wallet> response = new ApiResponse<>(
                true,
                "Wallet created successfully",
                wallet
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/wallet/{id}")
    public ResponseEntity<ApiResponse<Wallet>> getWallet(@Positive @PathVariable UUID id){
        Wallet wallet = ledgerService.getWallet(id);

        ApiResponse<Wallet> response = new ApiResponse<>(
                true,
                "Wallet get successfully",
                wallet
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfers")
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody TransferRequest request
            ){
        TransferResponse transferResponse = ledgerService.transfer(idempotencyKey, request);

        ApiResponse<TransferResponse> response = new ApiResponse<>(
                true,
                "Transfer created successfully",
                transferResponse
        );

        return ResponseEntity.ok(response);
    }
}
