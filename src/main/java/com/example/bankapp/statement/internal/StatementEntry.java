package com.example.bankapp.statement.internal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "statement_entries")
@Getter
@NoArgsConstructor
public class StatementEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accountIban;
    private String description;
    private BigDecimal amount;
    private LocalDate date;
    private BigDecimal runningBalance;

    public StatementEntry(String accountIban, String description, BigDecimal amount, BigDecimal runningBalance) {
        this.accountIban = accountIban;
        this.description = description;
        this.amount = amount;
        this.date = LocalDate.now();
        this.runningBalance = runningBalance;
    }
}
