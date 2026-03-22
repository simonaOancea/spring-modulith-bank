package com.example.bankapp.notification.internal;

import org.springframework.stereotype.Component;

/**
 * DEMO: Uncomment the method below to see Spring Modulith's verify() catch the violation.
 *
 * The notification module declares allowedDependencies = {"account", "transfer"}.
 * Importing StatementEntry from statement's internal package violates this boundary.
 */
@Component
class BoundaryViolationExample {

    // Uncomment the method and import below to break the boundary verification test:
    //
    // import com.example.bankapp.statement.internal.StatementEntry;
    //
    // public void violateBoundary() {
    //     // This reaches into statement's internal package — not allowed!
    //     StatementEntry entry = new StatementEntry();
    // }
}
