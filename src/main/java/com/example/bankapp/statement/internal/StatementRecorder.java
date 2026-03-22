package com.example.bankapp.statement.internal;

import com.example.bankapp.transfer.TransferCompleted;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
class StatementRecorder {

    private final StatementEntryRepository entries;

    @ApplicationModuleListener
    void on(TransferCompleted event) {
        // Record debit entry for source account
        var debitEntry = new StatementEntry(
                event.sourceIban(),
                "Transfer to " + event.targetIban(),
                event.amount().negate(),
                BigDecimal.ZERO // simplified — real system would compute running balance
        );
        entries.save(debitEntry);

        // Record credit entry for target account
        var creditEntry = new StatementEntry(
                event.targetIban(),
                "Transfer from " + event.sourceIban(),
                event.amount(),
                BigDecimal.ZERO
        );
        entries.save(creditEntry);

        log.info("Recording transfer #{} for accounts {} and {}",
                event.transferId(), event.sourceIban(), event.targetIban());
    }
}
