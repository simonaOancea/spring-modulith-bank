package com.example.bankapp.transfer;

import com.example.bankapp.TestContainersConfiguration;
import com.example.bankapp.account.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;

import java.math.BigDecimal;

@ApplicationModuleTest(ApplicationModuleTest.BootstrapMode.DIRECT_DEPENDENCIES)
@Import(TestContainersConfiguration.class)
class TransferModuleIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private com.example.bankapp.transfer.internal.TransferService transferService;

    @Test
    void completingTransferPublishesEvents(Scenario scenario) {
        // Given: two accounts with funds
        var source = accountService.openAccount("Alice", "alice@example.com");
        accountService.credit(source.getIban(), new BigDecimal("1000.00"));
        var target = accountService.openAccount("Bob", "bob@example.com");

        // When: a transfer is initiated
        // Then: TransferCompleted event is published
        scenario.stimulate(() -> transferService.initiateTransfer(
                        source.getIban(), target.getIban(), new BigDecimal("500.00")))
                .andWaitForEventOfType(TransferCompleted.class)
                .matchingMappedValue(TransferCompleted::amount, new BigDecimal("500.00"))
                .toArrive();
    }
}
