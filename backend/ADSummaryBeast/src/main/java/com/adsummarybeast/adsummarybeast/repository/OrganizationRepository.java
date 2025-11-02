package com.adsummarybeast.adsummarybeast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.adsummarybeast.adsummarybeast.model.Organization;
import org.springframework.stereotype.Repository;


import java.util.*;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long>{


    Optional<Organization> findByName(String name);

    

} 
