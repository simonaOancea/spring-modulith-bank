package com.example.bankapp.statement;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlyStatementGenerated(
        String iban,
        YearMonth month,
        int entryCount,
        BigDecimal totalDebits,
        BigDecimal totalCredits) {
}
