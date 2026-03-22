package com.example.bankapp.transfer;

import org.springframework.modulith.events.Externalized;

import java.math.BigDecimal;

@Externalized("transfer-completed::#{#this.sourceIban()}")
public record TransferCompleted(Long transferId, String sourceIban, String targetIban, BigDecimal amount) {
}
