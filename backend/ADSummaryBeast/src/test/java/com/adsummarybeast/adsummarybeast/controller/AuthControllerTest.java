package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;
import com.adsummarybeast.adsummarybeast.service.JwtService;
import com.adsummarybeast.adsummarybeast.service.UserService;

import com.adsummarybeast.adsummarybeast.controller.AuthController;
import com.fasterxml.jackson.databind.ObjectMapper;
// import com.adsummarybeast.adsummarybeast.controller.AuthController;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockCookie;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.Cookie;

import static org.junit.jupiter.api.Assertions.*;



@WebMvcTest(AuthController.class)
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtService jwtService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testLoginSuccess() throws Exception{

        String email = "test@gmail.com";
        String password = "password";
        String token = "password";
        
        when(userService.authenticate(email, password)).thenReturn(true);
        
        when(jwtService.generateToken(email)).thenReturn(token);

        String requestBody = "{"
        + "\"email\": \"test@gmail.com\","
        + "\"password\": \"password\""
        + "}";

        // Act & Assert
        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isOk())
                // Check that a cookie header is set

                .andExpect(header().exists("Set-Cookie"))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.email").value(email));

    }

    @Test
    void testLoginFailure() throws Exception {
        // Arrange
        String email = "test@example.com";
        String password = "wrongpassword";

        when(userService.authenticate(email, password)).thenReturn(false);

        String requestBody = "{"
        + "\"email\": \"test@example.com\","
        + "\"password\": \"wrongpassword\""
        + "}";

        // Act & Assert
        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid credentials"));
    }

    @Test
    void testSignupSuccess() throws Exception {

        AppUser signupUser = new AppUser();
        signupUser.setEmail("newuser@gmail.com");
        signupUser.setDisplayName("Alice Cooper");
        signupUser.setPassword("password123");

        // Mock the service to return "success"
        when(userService.createNewUser(any(AppUser.class))).thenReturn("success");

        String requestBody = "{"
                + "\"email\": \"newuser@gmail.com\","
                + "\"displayName\": \"Alice Cooper\","
                + "\"password\": \"password123\""
                + "}";

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("newuser@gmail.com"))
                .andExpect(jsonPath("$.displayName").value("Alice Cooper"));

        
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userService).createNewUser(captor.capture());

        AppUser capturedUser = captor.getValue();
        assertEquals("newuser@gmail.com", capturedUser.getEmail());
        assertEquals("Alice Cooper", capturedUser.getDisplayName());
        assertEquals("password123", capturedUser.getPassword());
    }

    @Test
    void testSignupUserExists() throws Exception {

        AppUser signupUser = new AppUser();
        signupUser.setEmail("existing@gmail.com");

        // Mock the service to return "user exists"
        when(userService.createNewUser(any(AppUser.class))).thenReturn("user exists");

        String requestBody = "{"
                + "\"email\": \"existing@gmail.com\","
                + "\"displayName\": \"Bob Smith\","
                + "\"password\": \"password123\""
                + "}";

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("User already exists"));
        
        // Verify that service was called once
        verify(userService).createNewUser(any(AppUser.class));
    }

    @Test
    void testGetCurrentUserSuccess() throws Exception {
        // Arrange
        String token = "jwt-token";
        String email = "test@gmail.com";

        Organization org = new Organization();
        org.setId(10L);
        org.setName("TestOrg");
        org.setDefaultIndustry("Tech");

        AppUser user = new AppUser();
        user.setUserId(1L);
        user.setEmail(email);
        user.setDisplayName("Alice Cooper");
        user.setRole("Admin");
        user.setOrganization(org);

        // Mock service calls
        when(jwtService.extractEmail(token)).thenReturn(email);
        when(userService.getUser(email)).thenReturn(user);

        // Use MockCookie to simulate JWT in request
        MockCookie jwtCookie = new MockCookie("jwt", token);

        // Act & Assert
        mockMvc.perform(get("/api/auth/currentUser")
                        .cookie(jwtCookie)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.orgId").value(10))
                .andExpect(jsonPath("$.firstname").value("Alice"))
                .andExpect(jsonPath("$.lastname").value("Cooper"))
                .andExpect(jsonPath("$.role").value("Admin"))
                .andExpect(jsonPath("$.company").value("TestOrg"))
                .andExpect(jsonPath("$.industry").value("Tech"));
    }

    @Test
    void testGetCurrentUserUnauthorizedNoCookie() throws Exception {
        // No cookies provided
        mockMvc.perform(get("/api/auth/currentUser")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Not logged in"));
    }

    @Test
    void testGetCurrentUserUnauthorizedInvalidToken() throws Exception {
        // Invalid JWT or missing value
        MockCookie jwtCookie = new MockCookie("jwt", null); // token is null

        mockMvc.perform(get("/api/auth/currentUser")
                        .cookie(jwtCookie)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Not logged in"));
    }

    @Test
    void testGetCurrentUserCookieNameMismatch() throws Exception {
        MockCookie cookie = new MockCookie("other", "some-value");

        mockMvc.perform(get("/api/auth/currentUser")
                .cookie(cookie)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized())
            .andExpect(content().string("Not logged in"));
    }

    @Test
    void testCurrentUserSingleName() throws Exception {
        // Arrange
        String token = "jwt-token";
        String email = "singleword@gmail.com";

        Organization org = new Organization();
        org.setId(1L);
        org.setName("SoloCorp");
        org.setDefaultIndustry("Tech");

        AppUser user = new AppUser();
        user.setUserId(42L);
        user.setEmail(email);
        user.setDisplayName("Alice"); // single-word name
        user.setRole("User");
        user.setOrganization(org);

        when(jwtService.extractEmail(token)).thenReturn(email);
        when(userService.getUser(email)).thenReturn(user);

        MockCookie jwtCookie = new MockCookie("jwt", token);

        // Act & Assert
        mockMvc.perform(get("/api/auth/currentUser")
                        .cookie(jwtCookie)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstname").value("Alice"))
                .andExpect(jsonPath("$.lastname").value("")); // covers the branch
    }

    

    @Test
    void testCurrentUserUserIsNull() throws Exception {
        // Arrange
        String token = "jwt-token";

        when(jwtService.extractEmail(token)).thenReturn("missing@gmail.com");
        when(userService.getUser("missing@gmail.com")).thenReturn(null);

        MockCookie jwtCookie = new MockCookie("jwt", token);

        // Act & Assert
        mockMvc.perform(get("/api/auth/currentUser")
                        .cookie(jwtCookie)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Not logged in")); 
                
                // covers user == null branch
    }





    @Test
    void testLogout() throws Exception {
        mockMvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                // Verify cookie header is present
                .andExpect(header().string(HttpHeaders.SET_COOKIE, org.hamcrest.Matchers.containsString("jwt=;")))
                // Verify body
                .andExpect(content().string("Logged out"));
    }

    @Test
    void testUpdateProfileSuccess() throws Exception {
        // Arrange
        Organization org = new Organization();
        org.setName("Old Company");
        org.setDefaultIndustry("Old Industry");

        AppUser user = new AppUser();
        user.setUserId(1L);
        user.setEmail("oldemail@gmail.com");
        user.setDisplayName("Alice Cooper");
        user.setOrganization(org);

        MockCookie jwtCookie = new MockCookie("jwt", "dummyToken");

        when(jwtService.extractEmail("dummyToken")).thenReturn("oldemail@gmail.com");
        when(userService.getUser("oldemail@gmail.com")).thenReturn(user);

        // Profile updates
        String requestBody = "{"
                + "\"firstname\": \"Alice\","
                + "\"lastname\": \"Johnson\","
                + "\"email\": \"newemail@gmail.com\","
                + "\"company\": \"New Company\","
                + "\"industry\": \"Tech\""
                + "}";

        // Act & Assert
        mockMvc.perform(put("/api/auth/profile")
                        .cookie(jwtCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Profile updated successfully"))
                .andExpect(jsonPath("$.userId").value(1));

        // Verify that userService.updateUser was called with updated values
        verify(userService).updateUser(user);

        // Optional: check that the user object was updated correctly
        assert user.getDisplayName().equals("Alice Johnson");
        assert user.getEmail().equals("newemail@gmail.com");
        assert user.getOrganization().getName().equals("New Company");
        assert user.getOrganization().getDefaultIndustry().equals("Tech");
    }

    @Test
    void testUpdateProfileNoCookie() throws Exception {
        Map<String, Object> profileData = new HashMap<>();
        profileData.put("firstname", "Alice");

        mockMvc.perform(
                put("/api/auth/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileData))
        )
        .andExpect(status().isUnauthorized())
        .andExpect(content().string("User not found"));

        verifyNoInteractions(userService);
    }

    @Test
    void testUpdateProfileUnauthorized() throws Exception {
        // No cookie
        mockMvc.perform(put("/api/auth/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("User not found"));
    }

    @Test
    void testUpdateProfileExceptionThrown() throws Exception {
        String jwt = "fake-jwt";
        Cookie cookie = new Cookie("jwt", jwt);

        Map<String, Object> profileData = new HashMap<>();
        profileData.put("firstname", "Alice");

        AppUser user = new AppUser();
        user.setDisplayName("Alice Cooper");
        user.setOrganization(new Organization());

        when(jwtService.extractEmail(jwt)).thenReturn("test@gmail.com");
        when(userService.getUser("test@gmail.com")).thenReturn(user);

        // Mock updateUser to throw an exception
        doThrow(new RuntimeException("DB error")).when(userService).updateUser(any(AppUser.class));

        mockMvc.perform(
                put("/api/auth/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileData))
                        .cookie(cookie))
        .andExpect(status().isInternalServerError())
        .andExpect(content().string("Failed to update profile"));
    }

    @Test
    void testUpdateProfileJwtCookieNameMismatch() throws Exception {
    Cookie cookie = new Cookie("other", "value");

    Map<String, Object> profileData = new HashMap<>();
    profileData.put("firstname", "Alice");

    mockMvc.perform(
            put("/api/auth/profile")
                    .cookie(cookie)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(profileData))
    )
            .andExpect(status().isUnauthorized())
            .andExpect(content().string("User not found"));
}

    @Test
    void testUpdateProfileJwtCookieValueNull() throws Exception {
    Cookie cookie = new Cookie("jwt", null);

    Map<String, Object> profileData = new HashMap<>();
    profileData.put("firstname", "Alice");

    mockMvc.perform(
            put("/api/auth/profile")
                    .cookie(cookie)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(profileData))
    )
            .andExpect(status().isUnauthorized())
            .andExpect(content().string("User not found"));
}



    

    
    
}
