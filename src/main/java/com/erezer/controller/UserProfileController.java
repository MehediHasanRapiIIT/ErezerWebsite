package com.erezer.controller;

import com.erezer.dto.request.AddressRequest;
import com.erezer.dto.request.ChangePasswordRequest;
import com.erezer.dto.request.UpdateProfileRequest;
import com.erezer.dto.response.AddressResponse;
import com.erezer.dto.response.ApiResponse;
import com.erezer.dto.response.UserProfileResponse;
import com.erezer.security.SecurityUtils;
import com.erezer.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserProfileController {

    private final UserProfileService userProfileService;
    private final SecurityUtils securityUtils;

    public UserProfileController(UserProfileService userProfileService,
                                 SecurityUtils securityUtils) {
        this.userProfileService = userProfileService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile() {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(userProfileService.getProfile(userId)));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(
                userProfileService.updateProfile(userId, request), "Profile updated"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        userProfileService.changePassword(userId, request);
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully"));
    }

    // ── Addresses ────────────────────────────────────────────────────────────

    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses() {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(userProfileService.getAddresses(userId)));
    }

    @PostMapping("/addresses")
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @Valid @RequestBody AddressRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        AddressResponse address = userProfileService.addAddress(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(address, "Address added"));
    }

    @PutMapping("/addresses/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @PathVariable UUID id,
            @Valid @RequestBody AddressRequest request) {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(
                userProfileService.updateAddress(userId, id, request), "Address updated"));
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable UUID id) {
        UUID userId = securityUtils.getCurrentUserId();
        userProfileService.deleteAddress(userId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Address deleted"));
    }

    @PutMapping("/addresses/{id}/default")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefaultAddress(@PathVariable UUID id) {
        UUID userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success(
                userProfileService.setDefaultAddress(userId, id), "Default address updated"));
    }
}
