package com.flexmart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.AuditLog;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUserId(Long userId);

    List<AuditLog> findByEntityName(String entityName);
}