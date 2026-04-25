package com.erezer.service.impl;

import com.erezer.exception.InvalidOtpException;
import com.erezer.service.OtpService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
public class OtpServiceImpl implements OtpService {

    private static final int OTP_LENGTH = 6;
    private static final Duration OTP_TTL = Duration.ofMinutes(15);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RedisTemplate<String, String> redisTemplate;

    public OtpServiceImpl(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public String generateAndStore(String key, OtpPurpose purpose) {
        String otp = generateOtp();
        String redisKey = buildKey(key, purpose);
        redisTemplate.opsForValue().set(redisKey, otp, OTP_TTL);
        return otp;
    }

    @Override
    public boolean validate(String key, String otp, OtpPurpose purpose) {
        String redisKey = buildKey(key, purpose);
        String stored = redisTemplate.opsForValue().get(redisKey);
        if (stored == null) {
            throw new InvalidOtpException("OTP has expired or does not exist");
        }
        if (!stored.equals(otp)) {
            throw new InvalidOtpException("Invalid OTP");
        }
        redisTemplate.delete(redisKey);
        return true;
    }

    @Override
    public void invalidate(String key, OtpPurpose purpose) {
        redisTemplate.delete(buildKey(key, purpose));
    }

    private String generateOtp() {
        int code = RANDOM.nextInt(900_000) + 100_000; // always 6 digits
        return String.valueOf(code);
    }

    private String buildKey(String key, OtpPurpose purpose) {
        return "otp:" + purpose.name().toLowerCase() + ":" + key;
    }
}
