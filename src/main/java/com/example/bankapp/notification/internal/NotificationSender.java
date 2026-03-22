package com.example.bankapp.notification.internal;

import com.example.bankapp.account.AccountOpened;
import com.example.bankapp.transfer.TransferCompleted;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
class NotificationSender {

    @ApplicationModuleListener
    void on(AccountOpened event) {
        log.info("Sending welcome email to {} at {}", event.customerName(), event.email());
    }

    @ApplicationModuleListener
    void on(TransferCompleted event) {
        log.info("Sending transfer confirmation for transfer #{}, amount {}",
                event.transferId(), event.amount());
    }
}
