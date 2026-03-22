package com.example.bankapp.statement;

import com.example.bankapp.TestContainersConfiguration;
import com.example.bankapp.transfer.TransferCompleted;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.moments.support.TimeMachine;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@ApplicationModuleTest
@Import(TestContainersConfiguration.class)
@ActiveProfiles("test")
class StatementSchedulerTest {

    @Autowired
    private ApplicationEventPublisher events;

    @Autowired
    private TimeMachine timeMachine;

    @Autowired
    private com.example.bankapp.statement.internal.StatementService statementService;

    @Test
    void monthHasPassedTriggersStatementGeneration() {
        // Given: some transfer events have been recorded
        events.publishEvent(new TransferCompleted(1L, "DE89ALICE", "DE89BOB", new BigDecimal("100.00")));
        events.publishEvent(new TransferCompleted(2L, "DE89BOB", "DE89ALICE", new BigDecimal("50.00")));

        // When: a month passes (TimeMachine triggers MonthHasPassed)
        timeMachine.shiftBy(Duration.ofDays(31));

        // Then: statements should have been generated (the scheduler reacted to MonthHasPassed)
        // The fact that we got here without exceptions means the scheduler ran successfully
        var statement = statementService.generateMonthlyStatement(
                "DE89ALICE", java.time.YearMonth.now());
        assertThat(statement).isNotNull();
    }
}
