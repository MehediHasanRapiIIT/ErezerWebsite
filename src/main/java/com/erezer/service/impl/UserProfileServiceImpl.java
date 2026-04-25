package com.erezer.service.impl;

import com.erezer.dto.request.AddressRequest;
import com.erezer.dto.request.ChangePasswordRequest;
import com.erezer.dto.request.UpdateProfileRequest;
import com.erezer.dto.response.AddressResponse;
import com.erezer.dto.response.UserProfileResponse;
import com.erezer.entity.Address;
import com.erezer.entity.User;
import com.erezer.exception.BusinessRuleException;
import com.erezer.exception.ResourceNotFoundException;
import com.erezer.mapper.UserMapper;
import com.erezer.repository.AddressRepository;
import com.erezer.repository.UserRepository;
import com.erezer.service.UserProfileService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserProfileServiceImpl(UserRepository userRepository,
                                  AddressRepository addressRepository,
                                  PasswordEncoder passwordEncoder,
                                  UserMapper userMapper) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        User user = findUser(userId);
        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        if (request.avatarUrl() != null) {
            user.setAvatarUrl(request.avatarUrl());
        }
        return userMapper.toProfileResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        User user = findUser(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(UUID userId) {
        return addressRepository.findAllByUserId(userId)
                .stream()
                .map(userMapper::toAddressResponse)
                .toList();
    }

    @Override
    @Transactional
    public AddressResponse addAddress(UUID userId, AddressRequest request) {
        User user = findUser(userId);
        Address address = buildAddress(request, user);
        // If this is the first address, make it default
        if (addressRepository.findAllByUserId(userId).isEmpty()) {
            address.setDefaultAddress(true);
        }
        return userMapper.toAddressResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(UUID userId, UUID addressId, AddressRequest request) {
        Address address = findAddressOwned(userId, addressId);
        applyAddressFields(address, request);
        return userMapper.toAddressResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(UUID userId, UUID addressId) {
        Address address = findAddressOwned(userId, addressId);
        addressRepository.delete(address);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(UUID userId, UUID addressId) {
        findAddressOwned(userId, addressId); // ownership check
        addressRepository.clearDefaultForUser(userId);
        Address address = findAddressOwned(userId, addressId);
        address.setDefaultAddress(true);
        return userMapper.toAddressResponse(addressRepository.save(address));
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private Address findAddressOwned(UUID userId, UUID addressId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));
    }

    private Address buildAddress(AddressRequest request, User user) {
        Address address = new Address();
        address.setUser(user);
        applyAddressFields(address, request);
        return address;
    }

    private void applyAddressFields(Address address, AddressRequest request) {
        address.setLabel(request.label());
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setDistrict(request.district());
        address.setPostalCode(request.postalCode());
    }
}
