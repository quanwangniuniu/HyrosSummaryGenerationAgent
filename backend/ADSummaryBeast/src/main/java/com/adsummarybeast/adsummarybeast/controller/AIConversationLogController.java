package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationDetailDto;
import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationListItemDto;
import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationListResponse;
import com.adsummarybeast.adsummarybeast.dto.ai.PagedResponse;
import com.adsummarybeast.adsummarybeast.model.AIConversationStatus;
import com.adsummarybeast.adsummarybeast.repository.spec.AIConversationLogFilters;
import com.adsummarybeast.adsummarybeast.security.TenantContext;
import com.adsummarybeast.adsummarybeast.security.TenantContextService;
import com.adsummarybeast.adsummarybeast.service.AIConversationLogQueryService;
import com.adsummarybeast.adsummarybeast.web.BadRequestException;
import com.adsummarybeast.adsummarybeast.web.ForbiddenException;
import com.adsummarybeast.adsummarybeast.web.ApiErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/ai/conversations")
@Tag(name = "AI Conversations", description = "Read-only endpoints for auditing AI-assisted summary conversations.")
public class AIConversationLogController {

    private static final Logger log = LoggerFactory.getLogger(AIConversationLogController.class);

    private static final int MAX_PAGE_SIZE = 100;
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.desc("createdAt"));
    private static final Map<String, String> SORTABLE_COLUMNS;
    private static final Map<String, String> MODE_MAPPINGS;
    private static final Set<String> ALLOWED_TONES;
    private static final Set<String> ALLOWED_GRANULARITY;

    static {
        Map<String, String> sortable = new HashMap<>();
        sortable.put("createdat", "createdAt");
        sortable.put("created_at", "createdAt");
        sortable.put("createdAt", "createdAt");
        sortable.put("totaltokens", "totalTokens");
        sortable.put("total_tokens", "totalTokens");
        sortable.put("totalTokens", "totalTokens");
        sortable.put("totalpriceusd", "totalPriceUsd");
        sortable.put("total_price_usd", "totalPriceUsd");
        sortable.put("totalPriceUsd", "totalPriceUsd");
        sortable.put("totalpriceaud", "totalPriceAud");
        sortable.put("total_price_aud", "totalPriceAud");
        sortable.put("totalPriceAud", "totalPriceAud");
        sortable.put("durationms", "durationMs");
        sortable.put("duration_ms", "durationMs");
        sortable.put("durationMs", "durationMs");
        SORTABLE_COLUMNS = Collections.unmodifiableMap(sortable);

        Map<String, String> modeMappings = new HashMap<>();
        modeMappings.put("default", "Default Summary");
        modeMappings.put("default summary", "Default Summary");
        modeMappings.put("default-summary", "Default Summary");
        modeMappings.put("metric-specific", "Metric-Specific");
        modeMappings.put("metric specific", "Metric-Specific");
        modeMappings.put("metricspecific", "Metric-Specific");
        modeMappings.put("comparative", "Comparative Analysis");
        modeMappings.put("comparative analysis", "Comparative Analysis");
        modeMappings.put("forecasting", "Forecasting & Trends");
        modeMappings.put("forecasting & trends", "Forecasting & Trends");
        modeMappings.put("forecasting-trends", "Forecasting & Trends");
        MODE_MAPPINGS = Collections.unmodifiableMap(modeMappings);

        Set<String> tones = new HashSet<>();
        tones.add("professional");
        tones.add("casual");
        tones.add("technical");
        tones.add("executive");
        ALLOWED_TONES = Collections.unmodifiableSet(tones);

        Set<String> granularities = new HashSet<>();
        granularities.add("summary");
        granularities.add("detailed");
        granularities.add("comprehensive");
        ALLOWED_GRANULARITY = Collections.unmodifiableSet(granularities);
    }

    private final AIConversationLogQueryService queryService;
    private final TenantContextService tenantContextService;

    public AIConversationLogController(AIConversationLogQueryService queryService,
                                       TenantContextService tenantContextService) {
        this.queryService = queryService;
        this.tenantContextService = tenantContextService;
    }

    @Operation(
            summary = "List AI conversation logs",
            description = "Returns paginated AI conversation logs for the authenticated tenant."
                    + " The path is keyed by the primary key `id`. `conversationId` is not a resource identifier;"
                    + " it is a Dify session reference used for filtering only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List retrieved",
                    content = @Content(schema = @Schema(implementation = AIConversationListResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden for tenant",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PagedResponse<AIConversationListItemDto>> listConversations(
            HttpServletRequest request,
            @Parameter(description = "Zero-based page index.", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100).", example = "20")
            @RequestParam(value = "size", defaultValue = "20") int size,
            @Parameter(description = "Sort instructions. Accepts comma-delimited pairs (e.g. `createdAt,desc`) or repeated parameters.")
            @RequestParam(value = "sort", required = false) List<String> sort,
            @Parameter(description = "Optional organization scope to enforce. Must match the caller's tenant.")
            @RequestParam(value = "organizationId", required = false) Long organizationId,
            @Parameter(description = "Filter by owner user identifier.")
            @RequestParam(value = "userId", required = false) Long userId,
            @Parameter(description = "Filter by linked summary identifier.")
            @RequestParam(value = "summaryId", required = false) Long summaryId,
            @Parameter(description = "Filter by linked upload identifier.")
            @RequestParam(value = "uploadId", required = false) Long uploadId,
            @Parameter(description = "Filter by Dify session identifier (conversationId).")
            @RequestParam(value = "conversationId", required = false) String conversationId,
            @Parameter(description = "Filter by conversation mode (default, metric-specific, comparative, forecasting).")
            @RequestParam(value = "mode", required = false) String mode,
            @Parameter(description = "Filter by requested tone (professional, casual, technical, executive).")
            @RequestParam(value = "tone", required = false) String tone,
            @Parameter(description = "Filter by requested granularity (summary, detailed, comprehensive).")
            @RequestParam(value = "granularity", required = false) String granularity,
            @Parameter(description = "Filter by status (success, fallback, error).")
            @RequestParam(value = "status", required = false) String status,
            @Parameter(description = "Start of created_at date range (inclusive).", example = "2024-01-01")
            @RequestParam(value = "dateFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @Parameter(description = "End of created_at date range (inclusive).", example = "2024-01-31")
            @RequestParam(value = "dateTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {

        TenantContext context = tenantContextService.requireContext(request);
        validatePageArguments(page, size);

        if (organizationId != null && !organizationId.equals(context.getOrganizationId())) {
            throw new ForbiddenException("Cross-organization access is not permitted");
        }

        OffsetDateTime createdFrom = toStartOfDay(dateFrom);
        OffsetDateTime createdTo = toEndOfDay(dateTo);
        if (createdFrom != null && createdTo != null && createdFrom.isAfter(createdTo)) {
            throw new BadRequestException("dateFrom must be on or before dateTo");
        }

        AIConversationLogFilters.Builder filtersBuilder = AIConversationLogFilters.builder()
                .organizationId(context.getOrganizationId());

        if (userId != null) {
            filtersBuilder.userId(userId);
        }
        if (summaryId != null) {
            filtersBuilder.summaryId(summaryId);
        }
        if (uploadId != null) {
            filtersBuilder.uploadId(uploadId);
        }
        if (StringUtils.hasText(conversationId)) {
            filtersBuilder.conversationId(conversationId.trim());
        }
        if (StringUtils.hasText(mode)) {
            filtersBuilder.mode(resolveMode(mode));
        }
        if (StringUtils.hasText(tone)) {
            filtersBuilder.tone(resolveTone(tone));
        }
        if (StringUtils.hasText(granularity)) {
            filtersBuilder.granularity(resolveGranularity(granularity));
        }
        if (StringUtils.hasText(status)) {
            filtersBuilder.status(resolveStatus(status));
        }
        if (createdFrom != null) {
            filtersBuilder.createdFrom(createdFrom);
        }
        if (createdTo != null) {
            filtersBuilder.createdTo(createdTo);
        }

        Pageable pageable = PageRequest.of(page, size, resolveSort(sort));
        String traceId = resolveTraceId(request);
        Page<AIConversationListItemDto> pageResult = queryService.findConversations(filtersBuilder.build(), pageable);

        log.info("List AI conversations traceId={} orgId={} filters={} page={} size={} total={}",
                traceId, context.getOrganizationId(), filtersBuilder.build(), page, size, pageResult.getTotalElements());

        PagedResponse<AIConversationListItemDto> response = new PagedResponse<>(
                pageResult.getContent(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.getNumber(),
                pageResult.getSize()
        );
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get AI conversation detail",
            description = "Fetches a single AI conversation log entry by its primary key."
                    + " The UUID path parameter is the table primary key; `conversationId` remains a filter-only field.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detail retrieved",
                    content = @Content(schema = @Schema(implementation = AIConversationDetailDto.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden for tenant",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<AIConversationDetailDto> getConversation(
            HttpServletRequest request,
            @Parameter(description = "Primary key of the conversation log entry.")
            @PathVariable("id") UUID id) {
        TenantContext context = tenantContextService.requireContext(request);
        String traceId = resolveTraceId(request);
        AIConversationDetailDto detail = queryService.getConversation(id, context);
        log.info("Get AI conversation detail traceId={} orgId={} conversationId={} recordId={}",
                traceId, context.getOrganizationId(), detail.getConversationId(), detail.getId());
        return ResponseEntity.ok(detail);
    }

    private void validatePageArguments(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("page must be zero or positive");
        }
        if (size <= 0) {
            throw new BadRequestException("size must be greater than zero");
        }
        if (size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size must not exceed " + MAX_PAGE_SIZE);
        }
    }

    private Sort resolveSort(List<String> sortParams) {
        if (sortParams == null || sortParams.isEmpty()) {
            return DEFAULT_SORT;
        }

        List<Sort.Order> orders = new ArrayList<>();

        for (int i = 0; i < sortParams.size(); i++) {
            String token = sortParams.get(i);
            if (!StringUtils.hasText(token)) {
                continue;
            }

            String propertyToken;
            String directionToken = null;
            String trimmed = token.trim();

            if (trimmed.contains(",")) {
                String[] parts = trimmed.split(",");
                if (parts.length == 0) {
                    continue;
                }
                propertyToken = parts[0];
                if (parts.length > 1 && StringUtils.hasText(parts[1])) {
                    directionToken = parts[1];
                }
            } else {
                propertyToken = trimmed;
                if (i + 1 < sortParams.size()) {
                    String next = sortParams.get(i + 1);
                    if (isDirectionToken(next)) {
                        directionToken = next;
                        i++;
                    } else if (StringUtils.hasText(next)) {
                        throw new BadRequestException("Unsupported sort direction: " + next);
                    }
                }
            }

            String propertyKey = propertyToken.trim().toLowerCase(Locale.ENGLISH).replace(" ", "");
            String property = SORTABLE_COLUMNS.get(propertyKey);
            if (property == null) {
                throw new BadRequestException("Unsupported sort property: " + propertyToken);
            }

            Sort.Direction direction = Sort.Direction.DESC;
            if (directionToken != null) {
                try {
                    direction = Sort.Direction.fromString(directionToken.trim());
                } catch (IllegalArgumentException ex) {
                    throw new BadRequestException("Unsupported sort direction: " + directionToken);
                }
            }

            orders.add(new Sort.Order(direction, property));
        }

        return orders.isEmpty() ? DEFAULT_SORT : Sort.by(orders);
    }

    private boolean isDirectionToken(String value) {
        if (!StringUtils.hasText(value)) {
            return false;
        }
        String candidate = value.trim().toLowerCase(Locale.ENGLISH);
        return "asc".equals(candidate) || "desc".equals(candidate);
    }

    private OffsetDateTime toStartOfDay(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private OffsetDateTime toEndOfDay(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC).minusNanos(1);
    }

    private String resolveTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");
        if (StringUtils.hasText(traceId)) {
            return traceId;
        }
        return UUID.randomUUID().toString();
    }

    private String resolveMode(String raw) {
        String key = raw.trim().toLowerCase(Locale.ENGLISH);
        String mapped = MODE_MAPPINGS.get(key);
        if (mapped == null) {
            throw new BadRequestException("Unsupported mode value");
        }
        return mapped;
    }

    private String resolveTone(String raw) {
        String value = raw.trim().toLowerCase(Locale.ENGLISH);
        if (!ALLOWED_TONES.contains(value)) {
            throw new BadRequestException("Unsupported tone value");
        }
        return value;
    }

    private String resolveGranularity(String raw) {
        String value = raw.trim().toLowerCase(Locale.ENGLISH);
        if (!ALLOWED_GRANULARITY.contains(value)) {
            throw new BadRequestException("Unsupported granularity value");
        }
        return value;
    }

    private AIConversationStatus resolveStatus(String raw) {
        try {
            return AIConversationStatus.valueOf(raw.trim().toLowerCase(Locale.ENGLISH));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unsupported status value");
        }
    }
}
