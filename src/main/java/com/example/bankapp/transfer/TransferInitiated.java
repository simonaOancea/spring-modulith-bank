package com.example.bankapp.transfer;

import java.math.BigDecimal;

public record TransferInitiated(Long transferId, String sourceIban, String targetIban, BigDecimal amount) {
}
