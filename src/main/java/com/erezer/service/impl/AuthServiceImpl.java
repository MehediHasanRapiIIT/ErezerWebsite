package com.erezer.service.impl;

import com.erezer.dto.request.*;
import com.erezer.dto.response.AuthResponse;
import com.erezer.dto.response.UserSummaryResponse;
import com.erezer.entity.Role;
import com.erezer.entity.User;
import com.erezer.entity.UserStatus;
import com.erezer.exception.AccountNotActiveException;
import com.erezer.exception.DuplicateResourceException;
import com.erezer.exception.InvalidOtpException;
import com.erezer.exception.ResourceNotFoundException;
import com.erezer.repository.RoleRepository;
import com.erezer.repository.UserRepository;
import com.erezer.security.JwtTokenProvider;
import com.erezer.security.UserDetailsServiceImpl;
import com.erezer.service.AuthService;
import com.erezer.service.OtpService;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private static final String REFRESH_COOKIE = "refreshToken";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsServiceImpl userDetailsService;
    private final OtpService otpService;
    private final JavaMailSender mailSender;

    @Value("${app.twilio.account-sid:}")
    private String twilioAccountSid;

    @Value("${app.twilio.auth-token:}")
    private String twilioAuthToken;

    @Value("${app.twilio.from-number:}")
    private String twilioFromNumber;

    @Value("${spring.mail.username:noreply@erezer.com}")
    private String mailFrom;

    @Value("${jwt.refresh-token-expiry-ms}")
    private long refreshTokenExpiryMs;

    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider,
                           UserDetailsServiceImpl userDetailsService,
                           OtpService otpService,
                           JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
        this.otpService = otpService;
        this.mailSender = mailSender;
    }

    @PostConstruct
    public void initTwilio() {
        if (twilioAccountSid != null && !twilioAccountSid.isBlank()
                && !twilioAccountSid.startsWith("YOUR_")) {
            Twilio.init(twilioAccountSid, twilioAuthToken);
        }
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        }

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.PENDING);

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", "ROLE_CUSTOMER"));
        user.setRoles(Set.of(customerRole));

        userRepository.save(user);

        String otp = otpService.generateAndStore(request.email(), OtpPurpose.EMAIL_VERIFICATION);
        sendEmail(request.email(), "Verify your email",
                "Your verification OTP is: " + otp + "\nExpires in 15 minutes.");
    }

    @Override
    @Transactional
    public void verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.email()));

        otpService.validate(request.email(), request.otp(), OtpPurpose.EMAIL_VERIFICATION);

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    @Override
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AccountNotActiveException("Account is not active. Please verify your email.");
        }

        return buildAuthResponse(user, response);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidOtpException("Refresh token is missing");
        }
        String email = jwtTokenProvider.extractUserId(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return buildAuthResponse(user, response);
    }

    @Override
    public void logout(String refreshToken, HttpServletResponse response) {
        clearRefreshCookie(response);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            String otp = otpService.generateAndStore(request.email(), OtpPurpose.PASSWORD_RESET);
            sendEmail(request.email(), "Password Reset OTP",
                    "Your password reset OTP is: " + otp + "\nExpires in 15 minutes.");
        });
        // Always return 200 — don't reveal if email exists
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.email()));

        otpService.validate(request.email(), request.otp(), OtpPurpose.PASSWORD_RESET);

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Override
    public void otpLoginInit(OtpLoginInitRequest request) {
        User user = userRepository.findByPhone(request.phone())
                .orElseThrow(() -> new ResourceNotFoundException("User", "phone", request.phone()));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AccountNotActiveException("Account is not active");
        }

        String otp = otpService.generateAndStore(request.phone(), OtpPurpose.PHONE_LOGIN);
        sendSms(request.phone(), "Your FashionBD login OTP: " + otp + ". Expires in 15 minutes.");
    }

    @Override
    public AuthResponse otpLoginVerify(OtpLoginVerifyRequest request, HttpServletResponse response) {
        User user = userRepository.findByPhone(request.phone())
                .orElseThrow(() -> new ResourceNotFoundException("User", "phone", request.phone()));

        otpService.validate(request.phone(), request.otp(), OtpPurpose.PHONE_LOGIN);

        return buildAuthResponse(user, response);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(User user, HttpServletResponse response) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());

        setRefreshCookie(response, refreshToken);

        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        UserSummaryResponse summary = new UserSummaryResponse(
                user.getId(), user.getFullName(), user.getEmail(), roles, user.getStatus());

        return AuthResponse.of(accessToken, jwtTokenProvider.getAccessTokenExpiryMs(), summary);
    }

    private void setRefreshCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie(REFRESH_COOKIE, refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // set true in production
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge((int) (refreshTokenExpiryMs / 1000));
        response.addCookie(cookie);
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(REFRESH_COOKIE, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception e) {
            // In dev, log the OTP to console when mail server is not available
            log.warn("Mail server unavailable. Email to [{}] subject [{}]: {}", to, subject, body);
        }
    }

    private void sendSms(String to, String body) {
        if (twilioAccountSid == null || twilioAccountSid.startsWith("YOUR_")) return;
        Message.creator(new PhoneNumber("+88" + to), new PhoneNumber(twilioFromNumber), body).create();
    }
}
