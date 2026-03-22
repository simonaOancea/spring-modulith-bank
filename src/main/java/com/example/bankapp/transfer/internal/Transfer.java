package com.example.bankapp.transfer.internal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfers")
@Getter
@NoArgsConstructor
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sourceIban;
    private String targetIban;
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    private Instant timestamp;

    public Transfer(String sourceIban, String targetIban, BigDecimal amount) {
        this.sourceIban = sourceIban;
        this.targetIban = targetIban;
        this.amount = amount;
        this.status = TransferStatus.INITIATED;
        this.timestamp = Instant.now();
    }

    public void complete() {
        this.status = TransferStatus.COMPLETED;
    }

    public enum TransferStatus {
        INITIATED, COMPLETED, FAILED
    }
}
