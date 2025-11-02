package com.adsummarybeast.adsummarybeast.security;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.UserService;
import com.adsummarybeast.adsummarybeast.web.BadRequestException;
import com.adsummarybeast.adsummarybeast.web.UnauthorizedException;
import org.springframework.stereotype.Component;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Optional;

/**
 * Resolves {@link TenantContext} instances from inbound HTTP requests.
 */
@Component
public class TenantContextService {

    private final JwtService jwtService;
    private final UserService userService;

    public TenantContextService(JwtService jwtService, UserService userService) {
        this.jwtService = jwtService;
        this.userService = userService;
    }

    public TenantContext requireContext(HttpServletRequest request) {
        String token = extractToken(request)
                .orElseThrow(() -> new UnauthorizedException("Missing authentication token"));
        String email;
        try {
            email = jwtService.extractEmail(token);
        } catch (Exception ex) {
            throw new BadRequestException("Invalid authentication token");
        }

        AppUser user = userService.getUser(email);
        if (user == null || user.getOrganization() == null) {
            throw new UnauthorizedException("User session is invalid");
        }

        Long organizationId = user.getOrganization().getId();
        Long userId = user.getUserId();
        if (organizationId == null || userId == null) {
            throw new UnauthorizedException("User profile is incomplete");
        }

        return new TenantContext(organizationId, userId, email);
    }

    private Optional<String> extractToken(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        return Arrays.stream(request.getCookies())
                .filter(cookie -> "jwt".equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> value != null && !value.trim().isEmpty())
                .findFirst();
    }
}
