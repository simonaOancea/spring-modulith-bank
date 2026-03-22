package com.example.bankapp.compliance.internal;

import org.springframework.data.jpa.repository.JpaRepository;

interface ComplianceCheckRepository extends JpaRepository<ComplianceCheck, Long> {
}
