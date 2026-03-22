package com.example.bankapp.compliance.internal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "compliance_checks")
@Getter
@NoArgsConstructor
public class ComplianceCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long transferId;

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    private Instant checkedAt;

    public ComplianceCheck(Long transferId, RiskLevel riskLevel) {
        this.transferId = transferId;
        this.riskLevel = riskLevel;
        this.checkedAt = Instant.now();
    }

    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }
}
