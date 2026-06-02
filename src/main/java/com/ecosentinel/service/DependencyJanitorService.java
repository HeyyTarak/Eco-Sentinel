package com.ecosentinel.service;

import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

@Service
public class DependencyJanitorService {

    public Map<String, Object> scanForZombieLibraries() {
        List<String> unusedDependencies = new ArrayList<>();
        Map<String, Object> report = new HashMap<>();

        try {
            ProcessBuilder builder = new ProcessBuilder();
            // Using the Maven Wrapper for reliability on Mac/Linux
            builder.command("bash", "-c", "./mvnw test-compile dependency:analyze");
            builder.directory(new java.io.File(System.getProperty("user.dir")));
            builder.redirectErrorStream(true);

            Process process = builder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            boolean isCapturingUnused = false;

            while ((line = reader.readLine()) != null) {
                if (line.contains("Unused declared dependencies found:")) {
                    isCapturingUnused = true;
                    continue;
                }
                if (isCapturingUnused && (line.contains("Used undeclared dependencies") || line.contains("BUILD SUCCESS"))) {
                    isCapturingUnused = false;
                }
                if (isCapturingUnused && line.contains("[WARNING]") && line.contains(":")) {
                    unusedDependencies.add(line.replace("[WARNING]", "").trim());
                }
            }
            process.waitFor();

        } catch (Exception e) {
            report.put("error", e.getMessage());
            return report;
        }

        // --- ECO METRICS LOGIC ---
        int zombieCount = unusedDependencies.size();

        // Assume avg library + transitive bloat is 4.2MB
        double spaceSavedMB = zombieCount * 4.2;
        double spaceSavedTB = spaceSavedMB / 1048576.0;

        // Energy: 1GB stored for a year ≈ 0.015 kWh
        double energySavedKWh = (spaceSavedMB / 1024.0) * 0.015;

        // Carbon: Global avg 430g CO2 per kWh
        double carbonSavedGrams = energySavedKWh * 430;

        report.put("zombieCount", zombieCount);
        report.put("zombieLibraries", unusedDependencies);
        report.put("spaceSavedMB", String.format("%.2f", spaceSavedMB));
        report.put("spaceSavedTB", String.format("%.8f", spaceSavedTB));
        report.put("energySavedKWh", String.format("%.6f", energySavedKWh));
        report.put("carbonSavingsGrams", String.format("%.4f", carbonSavedGrams));
        report.put("status", zombieCount == 0 ? "CLEAN" : "BLOATED");

        return report;
    }
}