package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.SummaryReportLink;
import com.adsummarybeast.adsummarybeast.repository.SummaryReportLinkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SummaryReportLinkControllerTest {

    @Mock
    private SummaryReportLinkRepository repository;

    @InjectMocks
    private SummaryReportLinkController controller;

    private SummaryReportLink link(long id, long summaryId, long uploadId) {
        SummaryReportLink l = new SummaryReportLink();
        l.setId(id);
        l.setSummaryId(summaryId);
        l.setUploadId(uploadId);
        return l;
    }

    @Test
    void getAllReturnsRepositoryResult() {
        List<SummaryReportLink> data = Arrays.asList(link(1, 10, 100), link(2, 11, 101));
        when(repository.findAll()).thenReturn(data);

        List<SummaryReportLink> resp = controller.getAll();
        assertEquals(2, resp.size());
        verify(repository).findAll();
    }

    @Test
    void getBySummaryReturnsFilteredList() {
        when(repository.findBySummaryId(10L)).thenReturn(Collections.singletonList(link(1, 10, 100)));
        List<SummaryReportLink> resp = controller.getBySummary(10L);
        assertEquals(1, resp.size());
        assertEquals(10L, resp.get(0).getSummaryId());
        verify(repository).findBySummaryId(10L);
    }

    @Test
    void getByUploadReturnsFilteredList() {
        when(repository.findByUploadId(200L)).thenReturn(Collections.singletonList(link(3, 12, 200)));
        List<SummaryReportLink> resp = controller.getByUpload(200L);
        assertEquals(1, resp.size());
        assertEquals(200L, resp.get(0).getUploadId());
        verify(repository).findByUploadId(200L);
    }

    @Test
    void createPersistsAndReturnsEntity() {
        SummaryReportLink toSave = link(0, 15, 250);
        SummaryReportLink saved = link(9, 15, 250);
        when(repository.save(any(SummaryReportLink.class))).thenReturn(saved);

        SummaryReportLink resp = controller.create(toSave);
        assertEquals(9L, resp.getId());
        assertEquals(15L, resp.getSummaryId());
        assertEquals(250L, resp.getUploadId());
        verify(repository).save(eq(toSave));
    }
}

