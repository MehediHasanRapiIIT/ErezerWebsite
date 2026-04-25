package com.erezer.service;

import com.erezer.service.impl.OtpPurpose;

public interface OtpService {
    String generateAndStore(String key, OtpPurpose purpose);

    boolean validate(String key, String otp, OtpPurpose purpose);

    void invalidate(String key, OtpPurpose purpose);
}
