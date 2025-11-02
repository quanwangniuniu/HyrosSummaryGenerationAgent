package com.adsummarybeast.adsummarybeast.dto.ai;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "PagedResponse", description = "Generic pagination envelope used by the AI conversation APIs.")
public class PagedResponse<T> {

    @Schema(description = "Paged items.")
    private final List<T> content;
    @Schema(description = "Total number of elements available.")
    private final long totalElements;
    @Schema(description = "Total number of pages available.")
    private final int totalPages;
    @Schema(description = "Current page number (zero-indexed).")
    private final int page;
    @Schema(description = "Current page size.")
    private final int size;

    public PagedResponse(List<T> content, long totalElements, int totalPages, int page, int size) {
        this.content = content;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.page = page;
        this.size = size;
    }

    public List<T> getContent() {
        return content;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }
}
