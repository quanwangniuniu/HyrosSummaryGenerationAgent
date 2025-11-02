package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.Insight;
import com.adsummarybeast.adsummarybeast.repository.InsightRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/insights")
public class InsightController {

    private final InsightRepository repo;

    public InsightController(InsightRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Insight> getAll() {
        return repo.findAll();
    }

    @GetMapping("/summary/{summaryId}")
    public List<Insight> getBySummary(@PathVariable Long summaryId) {
        return repo.findBySummaryId(summaryId);
    }

    @GetMapping("/severity/{severity}")
    public List<Insight> getBySeverity(@PathVariable String severity) {
        return repo.findBySeverity(severity);
    }

    @PostMapping
    public Insight create(@RequestBody Insight insight) {
        insight.setDetectedAt(LocalDateTime.now());
        return repo.save(insight);
    }
}
