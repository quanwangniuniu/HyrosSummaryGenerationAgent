package com.adsummarybeast.adsummarybeast.service;

import com.adsummarybeast.adsummarybeast.model.AppUser;
import com.adsummarybeast.adsummarybeast.model.Organization;
import com.adsummarybeast.adsummarybeast.repository.OrganizationRepository;
import com.adsummarybeast.adsummarybeast.repository.UserRepository;
import com.adsummarybeast.adsummarybeast.service.OrganizationService;

import com.adsummarybeast.adsummarybeast.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;   // dependency

    @Mock
    private OrganizationRepository orgRepository;

    @Mock
    private OrganizationService orgService;

    @InjectMocks
    private UserService userService;

    private AppUser user = new AppUser();

    private Organization org = new Organization();

    @BeforeEach
    void setup(){

        user.setUserId(1L);

        user.setEmail("test@gmail.com");

        user.setPassword("password");

        user.setDisplayName("Alice Cooper");

        user.setRole("Executive");

        // user.setOrganization(org);

        user.setMfaEnabled(false);

        user.setTimezone("AEST");

        user.setCreatedAt(LocalDateTime.now());

    }

    @Test
    void testAuthenticateTrue(){

        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
        // when(userRepository.findAll)
        boolean result = userService.authenticate("test@gmail.com", "password");

        assertTrue(result);

        verify(userRepository).findByEmail("test@gmail.com");

    }

    @Test
    void testAuthenticateFalse(){

        when(userRepository.findByEmail("test1@gmail.com")).thenReturn(Optional.empty());
        // when(userRepository.findAll)
        boolean result = userService.authenticate("test1@gmail.com", "password");

        assertFalse(result);

        verify(userRepository).findByEmail("test1@gmail.com");

    }

    @Test
    void testGetUserNotNull(){
        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));
        // when(userRepository.findAll)
        // Act
        AppUser result = userService.getUser("test@gmail.com");

        // Assert
        assertNotNull(result);
        assertEquals("test@gmail.com", result.getEmail());
        assertEquals(1L, result.getUserId());

        verify(userRepository).findByEmail("test@gmail.com");
    }

    @Test
    void testGetUserNull(){
        when(userRepository.findByEmail("test1@gmail.com")).thenReturn(Optional.empty());
        // Act
        AppUser result = userService.getUser("test1@gmail.com");

        // Assert
        assertNull(result);

        verify(userRepository).findByEmail("test1@gmail.com");
    }

    @Test
    void testCreateNewUserExists(){

        // Arrange
        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(new AppUser()));

        // Act
        String result = userService.createNewUser(user);

        // Assert
        assertEquals("user exists", result);
        verify(userRepository).findByEmail("test@gmail.com");
        verify(userRepository, never()).save(any(AppUser.class));
        verifyNoInteractions(orgService);

    }

    @Test
    void TestCreateNewUserWithoutOrg(){
        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.empty());

        String result = userService.createNewUser(user);

        assertEquals("success", result);
        verify(userRepository).findByEmail("test@gmail.com");
        verify(userRepository).save(user);
        verifyNoInteractions(orgService);
        assertNull(user.getOrganization());

    }

    @Test
    void testCreateNewUserWithOrg(){

        user.setOrganization(org);

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.empty());

        when(orgService.getOrCreateOrganization(any(Organization.class)))
                .thenReturn(org);

        String result = userService.createNewUser(user);

        assertEquals("success", result);
        verify(userRepository).findByEmail("test@gmail.com");
        verify(orgService).getOrCreateOrganization(org);
        verify(userRepository).save(user);
        assertEquals(org, user.getOrganization());


    }    

    @Test 
    void testUpdateUser(){
        when(userRepository.save(user)).thenReturn(user);

        AppUser updatedUser = userService.updateUser(user);

        assertNotNull(updatedUser);
        assertEquals(user.getUserId(), updatedUser.getUserId());
        assertEquals(user.getEmail(), updatedUser.getEmail());
        verify(userRepository).save(user);  // verify save() was called
    }
}
