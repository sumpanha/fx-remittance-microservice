package com.ledgerservice.service.impl;

import com.ledgerservice.DTOs.request.CreateWalletRequest;
import com.ledgerservice.DTOs.request.TransferRequest;
import com.ledgerservice.DTOs.response.TransferResponse;
import com.ledgerservice.entity.EntryType;
import com.ledgerservice.entity.LedgerEntry;
import com.ledgerservice.entity.Wallet;
import com.ledgerservice.repository.IdempotencyRepository;
import com.ledgerservice.repository.LedgerEntryRepository;
import com.ledgerservice.repository.WalletRepository;
import com.ledgerservice.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LedgerServiceImpl implements LedgerService {

    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final IdempotencyRepository idempotencyRepository;

    @Override
    @Transactional
    public Wallet createWallet(CreateWalletRequest request) {

        BigDecimal initial = request.initialBalance() != null ? request.initialBalance() : BigDecimal.ZERO;

        Wallet wallet = new Wallet(
                UUID.randomUUID(),
                request.ownerId(),
                request.currency(),
                initial);
        return walletRepository.save(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public Wallet getWallet(UUID id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + id));
    }

    @Override
    @Transactional
    public TransferResponse transfer(String idempotency, TransferRequest request) {
        if(request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be positive");
        }
        if(request.fromWalletId().equals(request.toWalletId())){
            throw new IllegalArgumentException("Cannot transfer to the same wallet");
        }

        // Idempotency check
        var existing = idempotencyRepository.findById(idempotency);
        if(existing.isPresent()){

            return new TransferResponse(
                    existing.get().getTransferId(),
                    "DUPLICATE_IGNORED",
                    null,
                    null);
        }
        // Always lock in consistent UUID order to prevent deadlocks
        UUID firstId = request.fromWalletId().compareTo(request.toWalletId()) < 0 ? request.fromWalletId() : request.toWalletId();

        UUID secondId = firstId.equals(request.fromWalletId()) ? request.toWalletId() : request.fromWalletId();

        Wallet first = walletRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + firstId));

        Wallet second = walletRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found: " + secondId));

        Wallet fromWallet = first.getId().equals(request.fromWalletId()) ? first : second;

        Wallet toWallet = fromWallet == first ? second : first;

        String currency = request.currency().toUpperCase();

        if (!fromWallet.getCurrency().equals(currency) || !toWallet.getCurrency().equals(currency)){
            throw new IllegalArgumentException("Currency mismatch on wallets");
        }

        UUID transferId = UUID.randomUUID();
        fromWallet.debit(request.amount());
        toWallet.credit(request.amount());

        ledgerEntryRepository.save(new LedgerEntry(
                transferId,
                fromWallet.getId(),
                EntryType.DEBIT,
                request.amount(),
                currency,
                fromWallet.getBalance(),
                request.reference()
        ));
        ledgerEntryRepository.save(new LedgerEntry(
                transferId,
                fromWallet.getId(),
                EntryType.CREDIT,
                request.amount(),
                currency,
                toWallet.getBalance(),
                request.reference()
        ));
        return new TransferResponse(
                transferId,
                "COMPLETED",
                fromWallet.getBalance(),
                toWallet.getBalance());
    }
}
