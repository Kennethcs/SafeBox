package com.safebox.safebox.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.safebox.safebox.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> { }
