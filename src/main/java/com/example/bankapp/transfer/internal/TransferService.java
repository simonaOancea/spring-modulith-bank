package com.example.bankapp.transfer.internal;

import com.example.bankapp.account.AccountService;
import com.example.bankapp.transfer.TransferCompleted;
import com.example.bankapp.transfer.TransferInitiated;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final TransferRepository transfers;
    private final AccountService accountService;
    private final ApplicationEventPublisher events;

    @Transactional
    public Transfer initiateTransfer(String sourceIban, String targetIban, BigDecimal amount) {
        var transfer = new Transfer(sourceIban, targetIban, amount);
        transfers.save(transfer);

        log.info("Transfer #{} initiated: {} -> {}, amount {}", transfer.getId(), sourceIban, targetIban, amount);
        events.publishEvent(new TransferInitiated(transfer.getId(), sourceIban, targetIban, amount));

        // Execute the transfer
        accountService.debit(sourceIban, amount);
        accountService.credit(targetIban, amount);
        transfer.complete();
        transfers.save(transfer);

        log.info("Transfer #{} completed", transfer.getId());
        events.publishEvent(new TransferCompleted(transfer.getId(), sourceIban, targetIban, amount));

        return transfer;
    }
}
