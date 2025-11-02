package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationDetailDto;
import com.adsummarybeast.adsummarybeast.dto.ai.AIConversationListItemDto;
import com.adsummarybeast.adsummarybeast.mapper.AIConversationLogMapper;
import com.adsummarybeast.adsummarybeast.model.AIConversationLog;
import com.adsummarybeast.adsummarybeast.repository.AIConversationLogRepository;
import com.adsummarybeast.adsummarybeast.repository.spec.AIConversationLogFilters;
import com.adsummarybeast.adsummarybeast.repository.spec.AIConversationLogSpecifications;
import com.adsummarybeast.adsummarybeast.security.TenantContext;
import com.adsummarybeast.adsummarybeast.web.ForbiddenException;
import com.adsummarybeast.adsummarybeast.web.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AIConversationLogQueryService {

    private final AIConversationLogRepository repository;
    private final AIConversationLogMapper mapper;

    public AIConversationLogQueryService(AIConversationLogRepository repository,
                                         AIConversationLogMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<AIConversationListItemDto> findConversations(AIConversationLogFilters filters,
                                                             Pageable pageable) {
        Specification<AIConversationLog> specification = AIConversationLogSpecifications.withFilters(filters);
        Page<AIConversationLog> page = repository.findAll(specification, pageable);
        List<AIConversationListItemDto> content = page.stream()
                .map(mapper::toListItem)
                .collect(Collectors.toList());
        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

    public AIConversationDetailDto getConversation(UUID id, TenantContext context) {
        AIConversationLog log = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI conversation log not found"));

        if (!context.getOrganizationId().equals(log.getOrganizationId())) {
            throw new ForbiddenException("Access to this conversation is denied");
        }

        return mapper.toDetail(log);
    }
}
