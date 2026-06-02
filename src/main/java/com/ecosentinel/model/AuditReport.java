package com.ecosentinel.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "audit_reports")
public class AuditReport {
    @Id
    private String id;
    private String status;
    private String message;
    private LocalDateTime timestamp = LocalDateTime.now();
}