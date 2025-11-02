package com.adsummarybeast.adsummarybeast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.adsummarybeast.adsummarybeast.model.AppUser;
import org.springframework.stereotype.Repository;


import java.util.*;

@Repository
public interface UserRepository extends JpaRepository<AppUser, Long>{

    Optional<AppUser> findByEmail(String email);

    List<AppUser> findAll();

} 
