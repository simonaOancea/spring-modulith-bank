package com.example.bankapp.compliance.internal;

import com.example.bankapp.transfer.TransferInitiated;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
class AmlScreener {

    private final ComplianceCheckRepository checks;

    @ApplicationModuleListener
    void on(TransferInitiated event) {
        var riskLevel = assessRisk(event.amount());

        var check = new ComplianceCheck(event.transferId(), riskLevel);
        checks.save(check);

        log.info("Screening transfer #{}, amount {} — {}",
                event.transferId(), event.amount(), riskLevel);
    }

    private ComplianceCheck.RiskLevel assessRisk(BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            return ComplianceCheck.RiskLevel.HIGH;
        } else if (amount.compareTo(new BigDecimal("5000")) > 0) {
            return ComplianceCheck.RiskLevel.MEDIUM;
        }
        return ComplianceCheck.RiskLevel.LOW;
    }
}
