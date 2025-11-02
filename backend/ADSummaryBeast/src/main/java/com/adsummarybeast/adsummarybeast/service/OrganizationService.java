package com.adsummarybeast.adsummarybeast.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adsummarybeast.adsummarybeast.repository.*;
import com.adsummarybeast.adsummarybeast.model.*;

@Service
public class OrganizationService {

    private final OrganizationRepository orgRepository;

    public OrganizationService(OrganizationRepository orgRepository) {
        this.orgRepository = orgRepository;
    }

    @Transactional
    public Organization getOrCreateOrganization(Organization org) {
        

        if (org.getId() != null) {

            // fetch existing

            return orgRepository.findById(org.getId())
            .orElseThrow(() -> new RuntimeException("Organization not found"));

        } 
        
        else if (org.getName() != null) {

            return orgRepository.findByName(org.getName()).orElseGet(() -> orgRepository.save(org));
        } 
        
        else {
            throw new RuntimeException("Organization info missing");
        }
    }
}
