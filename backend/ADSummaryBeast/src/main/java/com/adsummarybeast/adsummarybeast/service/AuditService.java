package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.AuditEvent;
import com.adsummarybeast.adsummarybeast.repository.AuditEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class AuditService {

    @Autowired
    private AuditEventRepository auditEventRepository;

    /**
     * Log an audit event
     * Use REQUIRES_NEW to ensure audit logs are always recorded, even if the main transaction rolls back
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logEvent(String action, Long userId, Long organizationId,
                         Map<String, Object> details, String ipAddress) {

        AuditEvent event = new AuditEvent(action, userId, organizationId);
        event.setDetails(details);

        // If no IP address is provided, try to get it from the request
        if (ipAddress == null) {
            ipAddress = getClientIpAddress();
        }
        event.setIpAddress(ipAddress);

        auditEventRepository.save(event);
    }

    /**
     * Get the client IP address
     */
    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();

                // Check various possible headers
                String[] headers = {
                        "X-Forwarded-For",
                        "Proxy-Client-IP",
                        "WL-Proxy-Client-IP",
                        "HTTP_X_FORWARDED_FOR",
                        "HTTP_X_FORWARDED",
                        "HTTP_X_CLUSTER_CLIENT_IP",
                        "HTTP_CLIENT_IP",
                        "HTTP_FORWARDED_FOR",
                        "HTTP_FORWARDED"
                };

                for (String header : headers) {
                    String ip = request.getHeader(header);
                    if (ip != null && ip.length() > 0 && !"unknown".equalsIgnoreCase(ip)) {
                        // If there are multiple IPs, take the first one
                        if (ip.contains(",")) {
                            ip = ip.split(",")[0].trim();
                        }
                        return ip;
                    }
                }

                // If none found, return the remote address
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            // Ignore exception, return null
        }
        return null;
    }

    /**
     * Get audit logs for an organization
     */
    @Transactional(readOnly = true)
    public Page<AuditEvent> getOrganizationAuditLogs(Long organizationId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return auditEventRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable);
    }

    /**
     * Get audit logs for a user
     */
    @Transactional(readOnly = true)
    public Page<AuditEvent> getUserAuditLogs(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return auditEventRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * Get audit logs for a specific time range
     */
    @Transactional(readOnly = true)
    public List<AuditEvent> getAuditLogsByDateRange(Long userId, LocalDateTime start, LocalDateTime end) {
        return auditEventRepository.findByUserIdAndCreatedAtBetween(userId, start, end);
    }

    /**
     * Get audit logs for specific actions
     */
    @Transactional(readOnly = true)
    public List<AuditEvent> getAuditLogsByActions(Long organizationId, String... actions) {
        return auditEventRepository.findByOrganizationAndActions(
                organizationId,
                Arrays.asList(actions)
        );
    }

    /**
     * Search audit logs containing specific JSON data
     */
    @Transactional(readOnly = true)
    public List<AuditEvent> searchAuditLogsByDetails(String jsonFilter) {
        return auditEventRepository.findByDetailsContaining(jsonFilter);
    }
}