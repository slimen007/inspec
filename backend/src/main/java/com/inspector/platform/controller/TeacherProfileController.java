package com.inspector.platform.controller;

import com.inspector.platform.dto.ApiResponse;
import com.inspector.platform.dto.TeacherProfileRequest;
import com.inspector.platform.dto.TeacherProfileResponse;
import com.inspector.platform.service.TeacherProfileService;
import com.inspector.platform.entity.User;
import com.inspector.platform.repository.UserRepository;
import com.inspector.platform.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/teacher/profile")
@RequiredArgsConstructor
public class TeacherProfileController {

    private final TeacherProfileService profileService;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @PostMapping
    public ResponseEntity<ApiResponse<TeacherProfileResponse>> completeProfile(
            Authentication authentication,
            @Valid @RequestBody TeacherProfileRequest request) {
            
        Long userId = extractUserId(authentication);
        TeacherProfileResponse response = profileService.completeProfile(userId, request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Teacher profile completed successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<TeacherProfileResponse>> getProfile(
            Authentication authentication) {
            
        Long userId = extractUserId(authentication);
        TeacherProfileResponse response = profileService.getProfile(userId);
        
        return ResponseEntity.ok(ApiResponse.ok("Teacher profile retrieved successfully", response));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<TeacherProfileResponse>> updateProfile(
            Authentication authentication,
            @Valid @RequestBody TeacherProfileRequest request) {
            
        Long userId = extractUserId(authentication);
        TeacherProfileResponse response = profileService.updateProfile(userId, request);
        
        return ResponseEntity.ok(ApiResponse.ok("Teacher profile updated successfully", response));
    }

    @PostMapping("/photo")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadPhoto(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) {

        Long userId = extractUserId(authentication);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        String storedFileName = fileStorageService.storeFile(file, "profiles");
        String profileImageUrl = fileStorageService.getPublicUrl("profiles", storedFileName);
        user.setProfileImageUrl(profileImageUrl);
        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.ok("Profile photo uploaded successfully", Map.of(
                "profileImageUrl", profileImageUrl
        )));
    }

    private Long extractUserId(Authentication authentication) {
        String email = ((UserDetails) authentication.getPrincipal()).getUsername();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        return user.getId();
    }
}
