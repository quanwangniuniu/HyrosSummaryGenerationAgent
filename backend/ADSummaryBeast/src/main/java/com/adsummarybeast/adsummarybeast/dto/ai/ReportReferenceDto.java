package com.adsummarybeast.adsummarybeast.dto.ai;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ReportReference", description = "Reference to a generated summary that can be opened by the client.")
public final class ReportReferenceDto {

    @Schema(description = "Identifier of the linked summary.")
    private final Long summaryId;
    @Schema(description = "Hyperlink to retrieve the related summary.")
    private final String url;

    public ReportReferenceDto(Long summaryId, String url) {
        this.summaryId = summaryId;
        this.url = url;
    }

    public Long getSummaryId() {
        return summaryId;
    }

    public String getUrl() {
        return url;
    }
}
