package com.ecosentinel.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GitHubService {

    private final RestTemplate restTemplate = new RestTemplate();

    // 1. Fetch the raw diff from a Pull Request
    public String getPullRequestDiff(String repoOwner, String repoName, int prNumber) {
        String url = String.format("https://patch-diff.githubusercontent.com/raw/%s/%s/pull/%d.diff",
                repoOwner, repoName, prNumber);
        return restTemplate.getForObject(url, String.class);
    }

    // 2. Fetch the README content
    public String getReadme(String repoOwner, String repoName) {
        String url = String.format("https://raw.githubusercontent.com/%s/%s/main/README.md",
                repoOwner, repoName);
        return restTemplate.getForObject(url, String.class);
    }
}