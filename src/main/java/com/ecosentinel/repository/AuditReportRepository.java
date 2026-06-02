package com.ecosentinel.repository;

import com.ecosentinel.model.AuditReport;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditReportRepository extends MongoRepository<AuditReport, String> {
    // This gives us save(), findById(), findAll(), and delete() automatically!
}