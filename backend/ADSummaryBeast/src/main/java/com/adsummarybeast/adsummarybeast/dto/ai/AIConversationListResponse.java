package com.adsummarybeast.adsummarybeast.dto.ai;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "AIConversationListResponse", description = "Paginated AI conversation log entries.")
public final class AIConversationListResponse extends PagedResponse<AIConversationListItemDto> {

    public AIConversationListResponse(List<AIConversationListItemDto> content,
                                      long totalElements,
                                      int totalPages,
                                      int page,
                                      int size) {
        super(content, totalElements, totalPages, page, size);
    }
}
