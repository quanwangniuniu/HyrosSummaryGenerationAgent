package com.adsummarybeast.adsummarybeast.dto.ai;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "UsageSummary", description = "Aggregated token and pricing information captured during an AI conversation.")
public final class UsageSummaryDto {

    @Schema(description = "Total tokens consumed across all streaming events.")
    private final BigDecimal totalTokens;
    @Schema(description = "Total price in USD across all streaming events.")
    private final BigDecimal totalPriceUsd;
    @Schema(description = "Total price in AUD across all streaming events.")
    private final BigDecimal totalPriceAud;

    public UsageSummaryDto(BigDecimal totalTokens, BigDecimal totalPriceUsd, BigDecimal totalPriceAud) {
        this.totalTokens = totalTokens;
        this.totalPriceUsd = totalPriceUsd;
        this.totalPriceAud = totalPriceAud;
    }

    public BigDecimal getTotalTokens() {
        return totalTokens;
    }

    public BigDecimal getTotalPriceUsd() {
        return totalPriceUsd;
    }

    public BigDecimal getTotalPriceAud() {
        return totalPriceAud;
    }
}
