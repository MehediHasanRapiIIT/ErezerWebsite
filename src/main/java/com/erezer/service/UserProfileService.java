package com.erezer.service;

import com.erezer.dto.request.AddressRequest;
import com.erezer.dto.request.ChangePasswordRequest;
import com.erezer.dto.request.UpdateProfileRequest;
import com.erezer.dto.response.AddressResponse;
import com.erezer.dto.response.UserProfileResponse;

import java.util.List;
import java.util.UUID;

public interface UserProfileService {
    UserProfileResponse getProfile(UUID userId);

    UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request);

    void changePassword(UUID userId, ChangePasswordRequest request);

    List<AddressResponse> getAddresses(UUID userId);

    AddressResponse addAddress(UUID userId, AddressRequest request);

    AddressResponse updateAddress(UUID userId, UUID addressId, AddressRequest request);

    void deleteAddress(UUID userId, UUID addressId);

    AddressResponse setDefaultAddress(UUID userId, UUID addressId);
}
