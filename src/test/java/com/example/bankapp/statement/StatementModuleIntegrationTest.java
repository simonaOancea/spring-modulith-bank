package com.example.bankapp.statement;

import com.example.bankapp.TestContainersConfiguration;
import com.example.bankapp.transfer.TransferCompleted;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;

import java.math.BigDecimal;

@ApplicationModuleTest
@Import(TestContainersConfiguration.class)
class StatementModuleIntegrationTest {

    @Autowired
    private com.example.bankapp.statement.internal.StatementService statementService;

    @Test
    void transferCompletedRecordsStatementEntries(Scenario scenario) {
        // When: a TransferCompleted event is published
        scenario.publish(new TransferCompleted(1L, "DE89SOURCE", "DE89TARGET", new BigDecimal("500.00")))
                .andWaitForStateChange(() -> statementService.generateMonthlyStatement(
                        "DE89SOURCE", java.time.YearMonth.now()))
                .andVerify(result -> {
                    org.assertj.core.api.Assertions.assertThat(result.entryCount()).isGreaterThan(0);
                });
    }
}
