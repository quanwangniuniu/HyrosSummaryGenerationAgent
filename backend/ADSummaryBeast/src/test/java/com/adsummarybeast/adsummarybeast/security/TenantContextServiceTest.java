package com.adsummarybeast.adsummarybeast.security;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.UserService;
import com.adsummarybeast.adsummarybeast.web.BadRequestException;
import com.adsummarybeast.adsummarybeast.web.UnauthorizedException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;

import javax.servlet.http.Cookie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantContextServiceTest {

    private final JwtService jwtService = mock(JwtService.class);
    private final UserService userService = mock(UserService.class);
    private final TenantContextService tenantContextService = new TenantContextService(jwtService, userService);

    @Test
    void shouldResolveContextFromCookie() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("jwt", "token"));

        when(jwtService.extractEmail("token")).thenReturn("user@example.com");
        AppUser user = new AppUser();
        user.setUserId(7L);
        Organization organization = new Organization();
        organization.setId(42L);
        user.setOrganization(organization);
        when(userService.getUser("user@example.com")).thenReturn(user);

        TenantContext context = tenantContextService.requireContext(request);
        assertThat(context.getOrganizationId()).isEqualTo(42L);
        assertThat(context.getUserId()).isEqualTo(7L);
        assertThat(context.getEmail()).isEqualTo("user@example.com");
    }

    @Test
    void shouldThrowWhenTokenMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertThatThrownBy(() -> tenantContextService.requireContext(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Missing authentication token");
    }

    @Test
    void shouldThrowWhenTokenInvalid() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("jwt", "token"));
        when(jwtService.extractEmail("token")).thenThrow(new RuntimeException("bad token"));

        assertThatThrownBy(() -> tenantContextService.requireContext(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid authentication token");
    }

    @Test
    void shouldThrowWhenUserMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("jwt", "token"));
        when(jwtService.extractEmail("token")).thenReturn("user@example.com");
        when(userService.getUser("user@example.com")).thenReturn(null);

        assertThatThrownBy(() -> tenantContextService.requireContext(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("User session is invalid");
    }

    @Test
    void shouldThrowWhenOrganizationMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("jwt", "token"));
        when(jwtService.extractEmail("token")).thenReturn("user@example.com");
        AppUser user = new AppUser();
        user.setUserId(7L);
        when(userService.getUser("user@example.com")).thenReturn(user);

        assertThatThrownBy(() -> tenantContextService.requireContext(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("User session is invalid");
    }

    @Test
    void shouldThrowWhenIdentifiersMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("jwt", "token"));
        when(jwtService.extractEmail("token")).thenReturn("user@example.com");
        AppUser user = new AppUser();
        Organization organization = new Organization();
        organization.setId(null);
        user.setOrganization(organization);
        user.setUserId(null);
        when(userService.getUser("user@example.com")).thenReturn(user);

        assertThatThrownBy(() -> tenantContextService.requireContext(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("User profile is incomplete");
    }
}
