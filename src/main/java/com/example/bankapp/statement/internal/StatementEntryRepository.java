package com.example.bankapp.statement.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

interface StatementEntryRepository extends JpaRepository<StatementEntry, Long> {

    List<StatementEntry> findByAccountIbanAndDateBetween(String accountIban, LocalDate start, LocalDate end);

    List<StatementEntry> findByAccountIban(String accountIban);
}
