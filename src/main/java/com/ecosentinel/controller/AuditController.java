package com.ecosentinel.controller;

import com.ecosentinel.model.AuditReport;
import com.ecosentinel.repository.AuditReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    @Autowired
    private AuditReportRepository repository;

    @PostMapping("/test")
    public AuditReport createTestReport(@RequestBody AuditReport report) {
        return repository.save(report);
    }

    @GetMapping("/all")
    public List<AuditReport> getAllReports() {
        return repository.findAll();
    }
}