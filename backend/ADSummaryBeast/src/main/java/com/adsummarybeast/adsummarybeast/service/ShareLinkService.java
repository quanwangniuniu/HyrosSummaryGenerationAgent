package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.ShareLink;
import com.adsummarybeast.adsummarybeast.repository.ShareLinkRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class ShareLinkService {

    private final ShareLinkRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();

    public ShareLinkService(ShareLinkRepository repository) {
        this.repository = repository;
    }

    public List<ShareLink> getAllShareLinks() {
        return repository.findAll();
    }

    public List<ShareLink> getShareLinksForSummary(Long summaryId) {
        return repository.findBySummaryId(summaryId);
    }

    public ShareLink createShareLink(Long summaryId, Integer expiryHours) {
        ShareLink link = new ShareLink();
        link.setSummaryId(summaryId);
        link.setToken(generateToken());
        if (expiryHours != null) {
            link.setExpiresAt(Instant.now().plus(expiryHours, ChronoUnit.HOURS));
        }
        link.setRevoked(false);
        return repository.save(link);
    }

    public Optional<ShareLink> validateAndGetShareLink(String token) {
        Optional<ShareLink> link = repository.findByToken(token);
        if (!link.isPresent()) {
            return Optional.empty();
        }

        ShareLink found = link.get();
        if (found.isRevoked()) return Optional.empty();
        if (found.isExpired()) return Optional.empty();
        return Optional.of(found);
    }

    public boolean revokeShareLinkById(Long id) {
        Optional<ShareLink> link = repository.findById(id);
        if (!link.isPresent()) return false;
        ShareLink l = link.get();
        l.setRevoked(true);
        repository.save(l);
        return true;
    }

    public boolean deleteShareLink(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    private String generateToken() {
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
