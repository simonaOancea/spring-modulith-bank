package com.example.bankapp.statement.internal;

import com.example.bankapp.statement.MonthlyStatementGenerated;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatementService {

    private final StatementEntryRepository entries;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public MonthlyStatementGenerated generateMonthlyStatement(String iban, YearMonth month) {
        var start = month.atDay(1);
        var end = month.atEndOfMonth();

        var monthEntries = entries.findByAccountIbanAndDateBetween(iban, start, end);

        var totalDebits = monthEntries.stream()
                .map(StatementEntry::getAmount)
                .filter(a -> a.signum() < 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var totalCredits = monthEntries.stream()
                .map(StatementEntry::getAmount)
                .filter(a -> a.signum() > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var statement = new MonthlyStatementGenerated(
                iban, month, monthEntries.size(), totalDebits, totalCredits);

        log.info("Generated statement for {} ({}): {} entries, debits={}, credits={}",
                iban, month, monthEntries.size(), totalDebits, totalCredits);

        events.publishEvent(statement);
        return statement;
    }
}
