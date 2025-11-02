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
public class OrganizationServiceTest {

    @Mock
    private OrganizationRepository orgRepository;

    @InjectMocks
    private OrganizationService orgService;

    private Organization org;

    @BeforeEach
    void setup(){
        org = new Organization();

        org.setId(1L);

        org.setName("Company");

        org.setDefaultIndustry("Retail");

        org.setRetentionDays(100);

        org.setTimezone("UTC");

        org.setStaffSize("15-20 staff");

        org.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testGetOrCreateOrgByID(){
        when(orgRepository.findById(1L)).thenReturn(Optional.of(org));

        Organization result = orgService.getOrCreateOrganization(org);

        assertEquals(org, result);
        verify(orgRepository).findById(1L);

    }

    @Test
    void testGetOrCreateOrgWithNullId(){
        // org.setId(null);

        when(orgRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> orgService.getOrCreateOrganization(org));

        assertEquals("Organization not found", exception.getMessage());
        verify(orgRepository).findById(1L);


    }

    @Test
    void testGetOrCreateOrgByNameFound(){
        org.setId(null);
        when(orgRepository.findByName("Company")).thenReturn(Optional.of(org));

        Organization result = orgService.getOrCreateOrganization(org);

        assertEquals(org, result);

        verify(orgRepository).findByName("Company");

    }

    @Test
    void testGetOrCreateOrgByNameSaveNew(){

        org.setId(null);

        when(orgRepository.findByName("Company")).thenReturn(Optional.empty());
        when(orgRepository.save(org)).thenReturn(org);


        Organization result = orgService.getOrCreateOrganization(org);

        assertEquals(org, result);
        verify(orgRepository).findByName("Company");
        verify(orgRepository).save(org);

    }

    @Test
    void testGetOrCreateNoIdNoName(){
        org.setId(null);
        org.setName(null);

        RuntimeException exception = assertThrows(RuntimeException.class,         () -> orgService.getOrCreateOrganization(org));

        assertEquals("Organization info missing", exception.getMessage());
        verifyNoInteractions(orgRepository);
    }



    
}
