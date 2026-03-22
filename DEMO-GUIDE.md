# "The Architecture Decision You Can Undo" — Demo Guide

## Project Structure

```
com.example.bankapp
├── account/                          ← Account lifecycle (no dependencies)
│   ├── AccountOpened.java            ← Public event
│   ├── package-info.java
│   └── internal/
│       ├── Account.java              ← Entity: iban, balance, status
│       ├── AccountRepository.java
│       └── AccountService.java       ← openAccount() → publishes AccountOpened
│
├── transfer/                         ← Money movement (depends on: account)
│   ├── TransferInitiated.java        ← Public event
│   ├── TransferCompleted.java        ← Public event + @Externalized to Kafka
│   ├── package-info.java
│   └── internal/
│       ├── Transfer.java             ← Entity: source, target, amount, status
│       ├── TransferRepository.java
│       └── TransferService.java      ← initiateTransfer() → publishes both events
│
├── notification/                     ← Listens to account + transfer events
│   ├── package-info.java
│   └── internal/
│       ├── NotificationSender.java   ← @ApplicationModuleListener × 2
│       └── BoundaryViolationExample.java ← DEMO: uncomment to break verify()
│
├── statement/                        ← THE EXTRACTION CANDIDATE (listens to: transfer)
│   ├── MonthlyStatementGenerated.java ← Public event
│   ├── package-info.java
│   └── internal/
│       ├── StatementEntry.java       ← Entity: ledger entries
│       ├── StatementEntryRepository.java
│       ├── StatementRecorder.java    ← @ApplicationModuleListener on TransferCompleted
│       ├── StatementScheduler.java   ← @ApplicationModuleListener on MonthHasPassed
│       └── StatementService.java     ← generateMonthlyStatement()
│
└── compliance/                       ← Stays in monolith (listens to: transfer)
    ├── package-info.java
    └── internal/
        ├── ComplianceCheck.java      ← Entity: risk assessment
        ├── ComplianceCheckRepository.java
        └── AmlScreener.java          ← @ApplicationModuleListener on TransferInitiated
```

## Module Dependency Graph

```
account ←──── transfer ←──── statement
   │              │
   │              ├──── compliance
   │              │
   └──────────────┴──── notification
```

## Prerequisites

- Java 25 (`sdk install java 25-open`)
- Docker Desktop (for Testcontainers — Postgres + Kafka)
- No Maven installation needed (wrapper included)

## Pre-talk Setup

```bash
# Pull container images ahead of time (~1 min download)
docker pull postgres:16-alpine
docker pull confluentinc/cp-kafka:7.6.0

# Pre-compile so first test run is fast
./mvnw test-compile
```

### IDE Tabs to Have Open

1. `TransferService.java` — event publishing
2. `TransferCompleted.java` — `@Externalized` annotation
3. `StatementRecorder.java` — `@ApplicationModuleListener`
4. `StatementScheduler.java` — Moments API (`MonthHasPassed` listener)
5. `AmlScreener.java` — another listener (multi-consumer demo)
6. `ModularStructureTest.java` — the verify test
7. `BoundaryViolationExample.java` — the violation to uncomment

---

## Demo 1: Module Structure + Event Wiring (Act 3, ~2 min)

**After:** *"The most important architectural decision isn't how you deploy. It's where you draw boundaries."*

1. Show project tree — 5 modules, each with `internal/`
2. Open `transfer/package-info.java` → `allowedDependencies = {"account"}`
3. Open `TransferService.java` → `events.publishEvent(new TransferCompleted(...))`
4. Open `StatementRecorder.java` → `@ApplicationModuleListener void on(TransferCompleted event)`
5. Open `AmlScreener.java` → also listens to `TransferInitiated`

**Punchline:** *"This is an in-process Spring event today. The day you need statement generation to scale independently, this becomes a message on Kafka. The boundary doesn't change. Only the transport does."*

---

## Demo 2: Architecture as Code (Act 3, ~2 min)

**After:** *"Microservices enforce boundaries through network isolation. That works, but it's the most expensive way to prevent a bad import statement."*

```bash
# 1. Run verify — it passes
./mvnw test -Dtest=ModularStructureTest#verifyModularStructure

# 2. Open BoundaryViolationExample.java, uncomment the violateBoundary() method
# 3. Run again — it FAILS
./mvnw test -Dtest=ModularStructureTest#verifyModularStructure

# Expected error:
# Module 'notification' depends on module 'statement' via
# BoundaryViolationExample → StatementEntry. Allowed targets: account, transfer.

# 4. Re-comment the violation
```

**Punchline:** *"This is a test. It costs nothing. The microservices alternative is: deploy to separate containers, configure network policies, and hope nobody creates a shared library that couples them again."*

---

## Demo 3: Your Extraction Roadmap (Act 3, ~1 min)

```bash
./mvnw test -Dtest=ModularStructureTest#createModuleDocumentation
# Open target/spring-modulith-docs/components.puml
```

Shows: `account ← transfer ← {statement, compliance, notification}`

**Punchline:** *"When someone asks 'which module should we extract first?' — don't guess. Run this test. The diagram tells you."*

---

## Demo 4: Event Flow in Action (Act 3, ~2 min)

```bash
./mvnw test -Dtest=TransferModuleIntegrationTest
```

Watch the logs — one event, three modules react independently:
- `StatementRecorder: Recording transfer #1 for accounts DE89...`
- `AmlScreener: Screening transfer #1, amount €500.00 — LOW`
- `NotificationSender: Sending transfer confirmation...`

**Punchline:** *"And notice — this test only bootstrapped the transfer module. Spring Modulith figured out which listeners to include. In a microservices world, you'd need to spin up 4 services for this integration test."*

---

## Demo 5: The Innocent Module (Act 4, ~2 min)

**After:** The 4-signals table.

1. Open `StatementService.java` — simple query + arithmetic
2. Run: `./mvnw test -Dtest=StatementModuleIntegrationTest`
3. Switch to slide: scaling story (1K accounts → 500K accounts → 45-min batch → DB locks)

**Punchline:** *"Now you extract it. And because Spring Modulith already enforced the boundary, the extraction is straightforward."*

---

## Demo 6: What Stays in the Monolith (Act 4, ~1 min)

Show `AmlScreener.java` — simple rules, low volume, no scaling problem. One signal (release cadence) isn't enough.

**Punchline:** *"The compliance module stays in the monolith. And that's fine."*

---

## Demo 7: Free Transactional Outbox (Act 3/4, ~2 min)

After running a transfer test, show the `EVENT_PUBLICATION` table:
- Each event has `publication_date` and `completion_date`
- Failed listeners leave events with no completion date → retried on restart

**Punchline:** *"This is the transactional outbox pattern. Teams spend weeks building this with Debezium and Kafka Connect. You get it for free with one dependency."*

---

## Demo 8: One Annotation to Kafka (Act 4, ~2 min)

1. Open `TransferCompleted.java` → `@Externalized("transfer-completed::#{#this.sourceIban()}")`

```bash
./mvnw test -Dtest=TransferExternalizationTest
```

The event is published in-process AND sent to Kafka.

**Punchline:** *"The boundary was already enforced. The event was already defined. The extraction is adding one annotation and changing who listens where."*

---

## Demo 9: Time as an Event (Act 4, ~2 min)

1. Open `StatementScheduler.java` → listens to `MonthHasPassed` (Moments API)

```bash
./mvnw test -Dtest=StatementSchedulerTest
```

Test uses `TimeMachine` to fast-forward 31 days → triggers `MonthHasPassed` → statements generated.

**Punchline:** *"Time is just another event in your system. No special scheduling infrastructure. No cron jobs to maintain."*

---

## Talk Flow → Demo Mapping

| Talk Section | Demo | Duration |
|---|---|---|
| Act 3 — boundaries | Demo 1: module structure + event wiring | ~2 min |
| Act 3 — enforcement | Demo 2: verify() + boundary violation | ~2 min |
| Act 3 — documentation | Demo 3: auto-generated diagram | ~1 min |
| Act 3 — running events | Demo 4: transfer event flow test | ~2 min |
| Act 3/4 — outbox | Demo 7: EVENT_PUBLICATION table | ~2 min |
| Act 4 — extraction story | Demo 5: the "innocent" statement module | ~2 min |
| Act 4 — counterexample | Demo 6: compliance stays | ~1 min |
| Act 4 — Kafka extraction | Demo 8: @Externalized annotation | ~2 min |
| Act 4 — time events | Demo 9: Moments API + TimeMachine | ~2 min |
| **Total** | | **~16 min** |

## Quick Verification

```bash
# Full build + all tests
./mvnw clean verify

# Individual demos
./mvnw test -Dtest=ModularStructureTest#verifyModularStructure
./mvnw test -Dtest=ModularStructureTest#createModuleDocumentation
./mvnw test -Dtest=TransferModuleIntegrationTest
./mvnw test -Dtest=TransferExternalizationTest
./mvnw test -Dtest=StatementModuleIntegrationTest
./mvnw test -Dtest=StatementSchedulerTest
```
