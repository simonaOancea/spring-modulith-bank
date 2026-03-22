package com.example.bankapp.account;

import com.example.bankapp.account.internal.Account;
import com.example.bankapp.account.internal.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accounts;
    private final ApplicationEventPublisher events;

    @Transactional
    public Account openAccount(String customerName, String email) {
        var iban = generateIban();
        var account = new Account(customerName, email, iban);
        accounts.save(account);

        log.info("Opened account {} for {}", iban, customerName);
        events.publishEvent(new AccountOpened(iban, customerName, email));

        return account;
    }

    @Transactional
    public void credit(String iban, BigDecimal amount) {
        var account = accounts.findByIban(iban)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + iban));
        account.credit(amount);
        accounts.save(account);
    }

    @Transactional
    public void debit(String iban, BigDecimal amount) {
        var account = accounts.findByIban(iban)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + iban));
        account.debit(amount);
        accounts.save(account);
    }

    private String generateIban() {
        return "DE89" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
    }
}
