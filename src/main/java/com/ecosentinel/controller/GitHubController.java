package com.ecosentinel.controller;

import com.ecosentinel.model.AuditReport;
import com.ecosentinel.repository.AuditReportRepository;
import com.ecosentinel.service.AIService;
import com.ecosentinel.service.GitHubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/github")
public class GitHubController {

    @Autowired
    private GitHubService gitHubService;

    @Autowired
    private AIService aiService;

    @Autowired
    private AuditReportRepository repository;

    @GetMapping("/analyze")
    public String analyzePR(@RequestParam String owner,
                            @RequestParam String repo,
                            @RequestParam int pr) {

        // Step 1: Fetch raw data from GitHub
        String diff = gitHubService.getPullRequestDiff(owner, repo, pr);
        String readme = gitHubService.getReadme(owner, repo);

        if (diff == null || readme == null) {
            return "Error: Could not retrieve data from GitHub. Check repo/PR details.";
        }

        // Step 2: Get the AI review
        String aiReview = aiService.analyzeCode(diff, readme);

        // Step 3: Save results to MongoDB Atlas
        AuditReport report = new AuditReport();
        report.setStatus("COMPLETED");
        report.setMessage("Audit for " + repo + " PR#" + pr + ": " + aiReview);
        repository.save(report);

        return aiReview;
    }
}