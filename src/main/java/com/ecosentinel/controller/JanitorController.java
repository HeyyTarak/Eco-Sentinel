package com.ecosentinel.controller;

import com.ecosentinel.service.DependencyJanitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/janitor")
public class JanitorController {

    @Autowired
    private DependencyJanitorService janitorService;

    @GetMapping("/scan")
    public Map<String, Object> runBloatScan() {
        return janitorService.scanForZombieLibraries();
    }
}