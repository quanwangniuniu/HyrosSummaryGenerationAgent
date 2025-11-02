package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.SummaryReportLink;
import com.adsummarybeast.adsummarybeast.repository.SummaryReportLinkRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/summary-links")
public class SummaryReportLinkController {

    private final SummaryReportLinkRepository repo;

    public SummaryReportLinkController(SummaryReportLinkRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<SummaryReportLink> getAll() {
        return repo.findAll();
    }

    @GetMapping("/summary/{summaryId}")
    public List<SummaryReportLink> getBySummary(@PathVariable Long summaryId) {
        return repo.findBySummaryId(summaryId);
    }

    @GetMapping("/upload/{uploadId}")
    public List<SummaryReportLink> getByUpload(@PathVariable Long uploadId) {
        return repo.findByUploadId(uploadId);
    }

    @PostMapping
    public SummaryReportLink create(@RequestBody SummaryReportLink link) {
        return repo.save(link);
    }
}
