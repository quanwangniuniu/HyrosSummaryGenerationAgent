package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.SummaryTemplate;
import com.adsummarybeast.adsummarybeast.repository.SummaryTemplateRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {

    private final SummaryTemplateRepository summaryTemplateRepository;

    public TemplateController(SummaryTemplateRepository summaryTemplateRepository) {
        this.summaryTemplateRepository = summaryTemplateRepository;
    }

    @GetMapping
    public List<SummaryTemplate> getAllTemplates() {
        return summaryTemplateRepository.findAll();
    }

    @GetMapping("/org/{orgId}")
    public List<SummaryTemplate> getByOrg(@PathVariable Long orgId) {
        return summaryTemplateRepository.findByOrganizationId(orgId);
    }

    @PostMapping
    public SummaryTemplate createTemplate(@RequestBody SummaryTemplate template) {
        return summaryTemplateRepository.save(template);
    }
}
