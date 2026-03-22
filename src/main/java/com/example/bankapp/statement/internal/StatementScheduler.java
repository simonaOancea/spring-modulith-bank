package com.example.bankapp.statement.internal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.modulith.moments.MonthHasPassed;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
class StatementScheduler {

    private final StatementEntryRepository entries;
    private final StatementService statementService;

    @ApplicationModuleListener
    void on(MonthHasPassed event) {
        var month = event.getMonth();

        log.info("Month {} has passed — generating statements", month);

        // Find all accounts that have entries and generate statements
        var ibans = entries.findAll().stream()
                .map(StatementEntry::getAccountIban)
                .distinct()
                .toList();

        for (var iban : ibans) {
            statementService.generateMonthlyStatement(iban, month);
        }

        log.info("Generated {} monthly statements for {}", ibans.size(), month);
    }
}
