package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.ShareLink;
import com.adsummarybeast.adsummarybeast.repository.ShareLinkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShareLinkServiceTest {

    @Mock
    private ShareLinkRepository repository;

    @InjectMocks
    private ShareLinkService service;

    @Test
    void getAllAndBySummaryReturnRepositoryResults() {
        when(repository.findAll()).thenReturn(Arrays.asList(new ShareLink(), new ShareLink()));
        assertEquals(2, service.getAllShareLinks().size());

        when(repository.findBySummaryId(5L)).thenReturn(Collections.singletonList(new ShareLink()));
        assertEquals(1, service.getShareLinksForSummary(5L).size());
    }

    @Test
    void createShareLinkPopulatesFieldsAndSaves() {
        when(repository.save(any(ShareLink.class))).thenAnswer(inv -> inv.getArgument(0));

        ShareLink link = service.createShareLink(7L, 24);
        assertEquals(7L, link.getSummaryId());
        assertFalse(link.isRevoked());
        assertNotNull(link.getToken());
        assertTrue(link.getToken().length() > 0);
        assertNotNull(link.getExpiresAt());

        // expiresAt should be roughly now+24h (allow small skew)
        long diffHours = ChronoUnit.HOURS.between(Instant.now(), link.getExpiresAt());
        assertTrue(diffHours <= 24 && diffHours >= 23, "expiresAt should be ~24h in future");

        ArgumentCaptor<ShareLink> captor = ArgumentCaptor.forClass(ShareLink.class);
        verify(repository).save(captor.capture());
        assertEquals(7L, captor.getValue().getSummaryId());
    }

    @Test
    void validateAndGetShareLinkRespectsMissingRevokedExpiredAndValid() {
        when(repository.findByToken("missing")).thenReturn(Optional.empty());
        assertFalse(service.validateAndGetShareLink("missing").isPresent());

        ShareLink revoked = new ShareLink();
        revoked.setRevoked(true);
        when(repository.findByToken("rev")).thenReturn(Optional.of(revoked));
        assertFalse(service.validateAndGetShareLink("rev").isPresent());

        ShareLink expired = new ShareLink();
        expired.setRevoked(false);
        expired.setExpiresAt(Instant.now().minusSeconds(10));
        when(repository.findByToken("exp")).thenReturn(Optional.of(expired));
        assertFalse(service.validateAndGetShareLink("exp").isPresent());

        ShareLink ok = new ShareLink();
        ok.setRevoked(false);
        ok.setExpiresAt(Instant.now().plusSeconds(3600));
        when(repository.findByToken("ok")).thenReturn(Optional.of(ok));
        assertTrue(service.validateAndGetShareLink("ok").isPresent());
    }

    @Test
    void revokeShareLinkByIdUpdatesFlagAndSaves() {
        ShareLink link = new ShareLink();
        link.setRevoked(false);
        when(repository.findById(1L)).thenReturn(Optional.of(link));

        assertTrue(service.revokeShareLinkById(1L));
        assertTrue(link.isRevoked());
        verify(repository).save(eq(link));

        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertFalse(service.revokeShareLinkById(2L));
        // ensure no additional save occurred beyond the first one
        verify(repository, times(1)).save(any());
    }

    @Test
    void deleteShareLinkUsesExistsById() {
        when(repository.existsById(10L)).thenReturn(true);
        assertTrue(service.deleteShareLink(10L));
        verify(repository).deleteById(10L);

        when(repository.existsById(11L)).thenReturn(false);
        assertFalse(service.deleteShareLink(11L));
        verify(repository, never()).deleteById(11L);
    }
}
