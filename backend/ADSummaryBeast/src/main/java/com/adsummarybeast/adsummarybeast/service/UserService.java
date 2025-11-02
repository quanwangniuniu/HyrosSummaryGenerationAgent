package com.adsummarybeast.adsummarybeast.service;

// import org.springframework.security.crypto.password.PasswordEncoder;
import com.adsummarybeast.adsummarybeast.repository.*;
import com.adsummarybeast.adsummarybeast.model.*;
import com.adsummarybeast.adsummarybeast.service.OrganizationService;
import org.springframework.transaction.annotation.Transactional;
// import com.adsummarybeast..adsummarybeast.mo;
import java.util.Optional;

// import com.ad

import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final OrganizationService orgService;
    // private final PasswordEncoder passwordEncoder;  // use BCrypt or similar for hashed passwords

    public UserService(UserRepository userRepository, OrganizationService orgService) {
        this.userRepository = userRepository;
        this.orgService = orgService;
    
    }

    @Transactional(readOnly = true)
    public boolean authenticate(String email, String password) {
        Optional<AppUser> userOpt = userRepository.findByEmail(email);
        System.out.println(userRepository.findAll().size());

        // System.out.println(userRepository.findAll().get(0).getEmail() +" "+ userRepository.findAll().get(0).getPassword());
        if (userOpt.isPresent()) {
            
            return true;
            
        }
        else{
            return false;
        }
    }

    @Transactional (readOnly = true)
    public AppUser getUser(String email){

        Optional<AppUser> userOpt = userRepository.findByEmail(email);


        if (userOpt.isPresent()){
            AppUser user = userOpt.get();
            
            // Force loading of organization information to resolve lazy loading issues
            if (user.getOrganization() != null) {
                // Trigger lazy loading to ensure that organizational information is loaded correctly.
                user.getOrganization().getName();
                user.getOrganization().getId();
                user.getOrganization().getDefaultIndustry();
            }
            
            return user;
        }
        else{
            return null;
        }
        

    }

    @Transactional
    public String createNewUser(AppUser newUser){

        Organization org = null;

        Optional<AppUser> userOpt = userRepository.findByEmail(newUser.getEmail());

        if (userOpt.isPresent()){

            return "user exists";
            
        }

        else{

            if (newUser.getOrganization() != null){

                org = orgService.getOrCreateOrganization(newUser.getOrganization());

            }

            newUser.setOrganization(org);

            userRepository.save(newUser);

            return "success";
        }
        
    }

    @Transactional
    public AppUser updateUser(AppUser user) {
        return userRepository.save(user);
    }

    // CREATE METHODS FOR CHECKING 


}

