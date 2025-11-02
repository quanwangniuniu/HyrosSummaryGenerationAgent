package com.adsummarybeast.adsummarybeast.controller;

import com.adsummarybeast.adsummarybeast.service.*;

import com.adsummarybeast.adsummarybeast.model.*;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.CrossOrigin;


import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie; // make sure this is imported too




// import java.net.http.HttpHeaders;


import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Cookie;
import java.util.HashMap;
import java.util.Map;
import java.util.HashMap;

import javax.annotation.PostConstruct;




@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService){
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AppUser loginUser) {
        System.out.println("THIS IS REACHING");
        String email = loginUser.getEmail();
        String password = loginUser.getPassword();
        Boolean authenticated = userService.authenticate(email, password);
        
        if (authenticated) {
            String token = jwtService.generateToken(email);

            ResponseCookie cookie = ResponseCookie.from("jwt", token).
                httpOnly(true).path("/")
                .maxAge(24 * 60 * 60) // 1 day
                .sameSite("Strict")   // prevent CSRF
                .build();
            
            Map<String, Object> response = new HashMap<>();
            
            response.put("message", "Login successful");

            response.put("email", email);

            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
            .body(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody AppUser signupUser){

        System.out.println(signupUser.getDisplayName());

        String message = userService.createNewUser(signupUser);

        if (message.equals("user exists")){

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User already exists");

        }
        else{

            return ResponseEntity.ok(signupUser);

        }
    }

    @GetMapping("/currentUser")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request){
        Cookie[] cookies = request.getCookies();

        if(cookies !=null){
            for (Cookie cookie: cookies){
                if ("jwt".equals(cookie.getName()) && cookie.getValue() != null){


                    String email = jwtService.extractEmail(cookie.getValue());

                    AppUser user = userService.getUser(email);
                    

                    if (user != null){

                        Map<String, Object> response = new HashMap<>();

                        // System.out.println(user.getDisplayName());

                        String[] nameParts = user.getDisplayName().split(" ");
                        String firstname = nameParts.length > 0 ? nameParts[0] : user.getDisplayName();
                        String lastname = nameParts.length > 1 ? nameParts[1] : "";

                        String role = user.getRole();

                        String company = user.getOrganization().getName();

                        Long orgId = user.getOrganization().getId();

                        String industry = user.getOrganization().getDefaultIndustry();

                        Long userID = user.getUserId();

                        response.put("email", email);

                        response.put("userId", userID);

                        response.put("orgId", orgId);

                        response.put("firstname", firstname);

                        response.put("lastname", lastname);

                        response.put("role", role);

                        response.put("company", company);

                        response.put("industry", industry);

                        return ResponseEntity.ok(response);
                    }

                    
                }
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
    }

    
   @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
    // Overwrite the cookie with the same name and an immediate expiry
    ResponseCookie cookie = ResponseCookie.from("jwt", "")
            .httpOnly(true)
            .path("/")
            .maxAge(0)        // expire immediately
            .sameSite("Strict")
            .build();

    return ResponseEntity
            .ok()
            .header(HttpHeaders.SET_COOKIE, cookie.toString())
            .body("Logged out");
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> profileData, HttpServletRequest request) {
        try {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("jwt".equals(cookie.getName()) && cookie.getValue() != null) {
                        String email = jwtService.extractEmail(cookie.getValue());
                        AppUser user = userService.getUser(email);
                        
                        if (user != null) {
                            // Update user fields
                            if (profileData.containsKey("firstname") || profileData.containsKey("lastname")) {
                                String[] nameParts = user.getDisplayName().split(" ");
                                String firstname = (String) profileData.getOrDefault("firstname", nameParts.length > 0 ? nameParts[0] : user.getDisplayName());
                                String lastname = (String) profileData.getOrDefault("lastname", nameParts.length > 1 ? nameParts[1] : "");
                                user.setDisplayName(firstname + " " + lastname);
                            }
                            
                            if (profileData.containsKey("email")) {
                                user.setEmail((String) profileData.get("email"));
                            }
                            
                            // Update organization fields if needed
                            if (user.getOrganization() != null) {
                                if (profileData.containsKey("company")) {
                                    user.getOrganization().setName((String) profileData.get("company"));
                                }
                                if (profileData.containsKey("industry")) {
                                    user.getOrganization().setDefaultIndustry((String) profileData.get("industry"));
                                }
                            }
                            
                            // Save updated user
                            userService.updateUser(user);
                            
                            Map<String, Object> response = new HashMap<>();
                            response.put("message", "Profile updated successfully");
                            response.put("userId", user.getUserId());
                            
                            return ResponseEntity.ok(response);
                        }
                    }
                }
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update profile");
        }
    }
}
