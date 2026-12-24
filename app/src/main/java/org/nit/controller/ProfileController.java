package org.nit.controller;

import lombok.AllArgsConstructor;
import org.nit.entities.UserInfo;
import org.nit.model.UserInfoDto;
import org.nit.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
public class ProfileController {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @GetMapping("/auth/v1/profile")
    public ResponseEntity<UserInfo> getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            UserInfo profile = userDetailsService.getProfile(username);
            if (profile != null) {
                // Return profile without the password
                profile.setPassword(null);
                return new ResponseEntity<>(profile, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(null, HttpStatus.UNAUTHORIZED);
    }

    @PutMapping("/auth/v1/profile")
    public ResponseEntity<String> updateProfile(@RequestBody UserInfoDto profileDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            UserInfo updated = userDetailsService.updateProfile(username, profileDto);
            if (updated != null) {
                return new ResponseEntity<>("Profile updated successfully", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
            }
        }
        return new ResponseEntity<>("Unauthenticated", HttpStatus.UNAUTHORIZED);
    }
}
