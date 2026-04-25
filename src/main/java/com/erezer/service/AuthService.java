package com.erezer.service;

import com.erezer.dto.request.*;
import com.erezer.dto.response.AuthResponse;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    void register(RegisterRequest request);

    void verifyEmail(VerifyEmailRequest request);

    AuthResponse login(LoginRequest request, HttpServletResponse response);

    AuthResponse refreshToken(String refreshToken, HttpServletResponse response);

    void logout(String refreshToken, HttpServletResponse response);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    void otpLoginInit(OtpLoginInitRequest request);

    AuthResponse otpLoginVerify(OtpLoginVerifyRequest request, HttpServletResponse response);
}
