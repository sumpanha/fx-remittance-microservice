package com.ledgerservice.service;

import com.ledgerservice.DTOs.request.CreateWalletRequest;
import com.ledgerservice.DTOs.request.TransferRequest;
import com.ledgerservice.DTOs.response.TransferResponse;
import com.ledgerservice.entity.Wallet;

import java.util.UUID;

public interface LedgerService {

     Wallet createWallet(CreateWalletRequest request);
     Wallet getWallet(UUID id);
     TransferResponse transfer(String idempotency, TransferRequest request);

}
