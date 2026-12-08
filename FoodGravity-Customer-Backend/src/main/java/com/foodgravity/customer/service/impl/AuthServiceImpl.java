package com.foodgravity.customer.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import com.foodgravity.customer.service.AuthService;
import com.foodgravity.customer.service.EmailService;
import com.foodgravity.customer.service.OtpService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import com.foodgravity.customer.entity.PasswordResetOtp;
import com.foodgravity.customer.entity.PendingRegistration;
import com.foodgravity.customer.exception.DuplicateResourceException;
import com.foodgravity.customer.exception.InvalidOtpException;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.PasswordResetOtpRepository;
import com.foodgravity.customer.repository.PendingRegistrationRepository;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.security.JwtService;
import com.foodgravity.customer.dto.request.*;
import com.foodgravity.customer.dto.response.*;
import com.foodgravity.customer.entity.User;

@Service
public class AuthServiceImpl implements AuthService {

   
	private final UserRepository userRepository;
	private final PendingRegistrationRepository pendingRegistrationRepository;
	private final PasswordEncoder passwordEncoder;
	private final OtpService otpService;
	private final EmailService emailService;
	private final JwtService jwtService;
	private final GoogleTokenServiceImpl googleTokenService;
	private final PasswordResetOtpRepository passwordResetOtpRepository;
	public AuthServiceImpl(
	        UserRepository userRepository,
	        PendingRegistrationRepository pendingRegistrationRepository,
	        PasswordEncoder passwordEncoder,
	        OtpService otpService,
	        EmailService emailService,
	        JwtService jwtService, PasswordResetOtpRepository passwordResetOtpRepository
	        ,GoogleTokenServiceImpl googleTokenService) {

	    this.userRepository = userRepository;
	    this.pendingRegistrationRepository = pendingRegistrationRepository;
	    this.passwordEncoder = passwordEncoder;
	    this.otpService = otpService;
	    this.emailService = emailService;
	    this.jwtService = jwtService;
	    this.googleTokenService = googleTokenService;
	    this.passwordResetOtpRepository = passwordResetOtpRepository;
	}
	@Override
	@Transactional
	public RegisterResponse register(RegisterRequest request) {
        // Step 1: Normalize email and mobile number
	    String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
	    String mobileNumber = request.getMobileNumber().trim();

	    // Step 2: Check whether a verified customer already exists
	    if (userRepository.existsByEmail(email)) {
	        throw new DuplicateResourceException(
	                "An account with this email already exists.");
	    }

	    if (userRepository.existsByMobileNumber(mobileNumber)) {
	        throw new DuplicateResourceException(
	                "An account with this mobile number already exists.");
	    }

	    // Step 3: Check existing pending registrations
	    Optional<PendingRegistration> emailPending =
	            pendingRegistrationRepository.findByEmail(email);

	    Optional<PendingRegistration> mobilePending =
	            pendingRegistrationRepository.findByMobileNumber(mobileNumber);

	    if (emailPending.isPresent() && mobilePending.isPresent()
	            && !emailPending.get().getId().equals(mobilePending.get().getId())) {

	        throw new DuplicateResourceException(
	                "This email and mobile number belong to different pending registrations.");
	    }

	    PendingRegistration existingPending = emailPending.orElse(
	            mobilePending.orElse(null));

	    if (existingPending != null) {

	        // Remove an expired pending registration
	        if (!existingPending.getRegistrationExpiresAt().isAfter(LocalDateTime.now())) {

	            pendingRegistrationRepository.delete(existingPending);

	        } else {

	            // Prevent using another person's pending registration
	            if (!existingPending.getEmail().equals(email)
	                    || !existingPending.getMobileNumber().equals(mobileNumber)) {

	                throw new DuplicateResourceException(
	                        "Email or mobile number is already used in a pending registration.");
	            }

	            throw new DuplicateResourceException(
	                    "Registration is already pending. Please verify your email or request a new OTP.");
	        }
	    }

	    // Step 4: Generate OTP
	    String otp = otpService.generateOtp();

	    // Step 5: Create pending registration
	    PendingRegistration pending = new PendingRegistration();

	    pending.setFullName(request.getFullName().trim());
	    pending.setEmail(email);
	    pending.setMobileNumber(mobileNumber);

	    // Never store the original password
	    pending.setPasswordHash(
	            passwordEncoder.encode(request.getPassword()));

	    // Never store the original OTP
	    pending.setOtpHash(
	            otpService.hashOtp(otp));

	    LocalDateTime currentTime = LocalDateTime.now();

	    // OTP expires after 5 minutes
	    pending.setExpiresAt(currentTime.plusMinutes(5));

	    // Registration expires after 24 hours
	    pending.setRegistrationExpiresAt(currentTime.plusHours(24));

	    pending.setLastOtpSentAt(currentTime);
	    pending.setAttempts(0);

	    // Step 6: Save pending registration
	    pendingRegistrationRepository.save(pending);

	    // Step 7: Send OTP to customer's email
	    emailService.sendOtpEmail(email, otp);

	    // Step 8: Return response
	    RegisterResponse response = new RegisterResponse();

	    response.setFullName(pending.getFullName());
	    response.setEmail(pending.getEmail());
	    response.setEmailVerified(false);
	    response.setMessage(
	            "Registration initiated successfully. Please verify your email using the OTP.");

	    return response;
	}
  
    @Transactional(noRollbackFor = InvalidOtpException.class)
    public void verifyEmail(VerifyEmailRequest request) {

        // Step 1: Normalize email
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // Step 2: Find pending registration
        PendingRegistration pending = pendingRegistrationRepository
                .findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No pending registration found for this email."));
        LocalDateTime currentTime = LocalDateTime.now();

        // Step 3: Check registration expiry (24 hours)
        if (!pending.getRegistrationExpiresAt().isAfter(currentTime)) {

            pendingRegistrationRepository.delete(pending);

            throw new InvalidOtpException(
                    "Registration has expired. Please register again.");
        }

        // Step 4: Check OTP expiry (5 minutes)
        if (!pending.getExpiresAt().isAfter(currentTime)) {

            throw new InvalidOtpException(
                    "OTP has expired. Please request a new OTP.");
        }

        // Step 5: Check maximum OTP attempts
        if (pending.getAttempts() >= 5) {

            pendingRegistrationRepository.delete(pending);

            throw new InvalidOtpException(
                    "Maximum OTP attempts exceeded. Please register again.");
        }

        // Step 6: Verify OTP
        boolean validOtp = otpService.verifyOtp(
                request.getOtp(),
                pending.getOtpHash());

        if (!validOtp) {

            int attempts = pending.getAttempts() + 1;

            pending.setAttempts(attempts);

            if (attempts >= 5) {
                pendingRegistrationRepository.delete(pending);

                throw new InvalidOtpException(
                        "Maximum OTP attempts exceeded. Please register again.");
            }

            pendingRegistrationRepository.save(pending);

            throw new InvalidOtpException(
                    "Invalid OTP. Attempts remaining: " + (5 - attempts));
        }

        // Step 7: Create permanent customer account
        User user = new User();

        user.setFullName(pending.getFullName());
        user.setEmail(pending.getEmail());
        user.setMobileNumber(pending.getMobileNumber());
        user.setPassword(pending.getPasswordHash());

        user.setEmailVerified(true);
        user.setAccountStatus("ACTIVE");
        LocalDateTime now = LocalDateTime.now();

        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        // Step 8: Save customer in users table
        userRepository.save(user);

        // Step 9: Delete temporary registration
        pendingRegistrationRepository.delete(pending);
    }
    
    @Override
    @Transactional
    public void resendOtp(ResendOtpRequest request) {

        // Step 1: Normalize email
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // Step 2: Find pending registration
        Optional<PendingRegistration> pendingOptional =
                pendingRegistrationRepository.findByEmail(email);

        if (pendingOptional.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No pending registration found for this email.");
        }

        PendingRegistration pending = pendingOptional.get();

        LocalDateTime currentTime = LocalDateTime.now();

        // Step 3: Check registration expiry (24 hours)
        if (!pending.getRegistrationExpiresAt().isAfter(currentTime)) {
            throw new InvalidOtpException(
                    "Registration has expired. Please register again.");
        }

        // Step 4: Check maximum incorrect attempts
        if (pending.getAttempts() >= 5) {
            throw new InvalidOtpException(
                    "Maximum OTP attempts exceeded. Please register again.");
        }

        // Step 5: Check 60-second resend cooldown
        long secondsSinceLastOtp = Duration.between(
                pending.getLastOtpSentAt(),
                currentTime
        ).getSeconds();

        if (secondsSinceLastOtp < 60) {

            long remainingSeconds = 60 - secondsSinceLastOtp;

            throw new InvalidOtpException(
                    "Please wait " + remainingSeconds
                    + " seconds before requesting another OTP.");
        }

        // Step 6: Generate a new OTP
        String otp = otpService.generateOtp();

        // Step 7: Store the hashed OTP
        pending.setOtpHash(otpService.hashOtp(otp));

        // Step 8: Set new OTP expiry (5 minutes)
        pending.setExpiresAt(currentTime.plusMinutes(5));

        // Step 9: Update last OTP sent time
        pending.setLastOtpSentAt(currentTime);

        // Do not reset attempts.
        // The maximum of 5 incorrect attempts applies to the registration.

        // Step 10: Save updated registration
        pendingRegistrationRepository.save(pending);

        // Step 11: Send new OTP email
        emailService.sendOtpEmail(email, otp);
    }
    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        // Step 1: Normalize email
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // Step 2: Find customer using email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invalid email or password."));

        // Step 3: Check whether email is verified
        if (!user.isEmailVerified()) {
            throw new InvalidOtpException(
                    "Please verify your email before logging in.");
        }

        // Step 4: Check account status
        if (!"ACTIVE".equals(user.getAccountStatus())) {
            throw new InvalidOtpException(
                    "Your account is not active.");
        }

        // Step 5: Verify password
        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new ResourceNotFoundException(
                    "Invalid email or password.");
        }

        // Step 6: Generate JWT token
        String token = jwtService.generateToken(user.getEmail());

        // Step 7: Prepare login response
        LoginResponse response = new LoginResponse();

        response.setUserId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setAccessToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(86400L);
        response.setMessage("Login successful.");

        return response;
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {

        Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());

        // Do not reveal whether an email address is registered.
        if (optionalUser.isEmpty()) {
            return;
        }

        User user = optionalUser.get();

        if (!user.isEmailVerified()) {
            return;
        }

        // Generate a new OTP.
        String otp = otpService.generateOtp();

        // Remove previous unused reset OTPs.
        passwordResetOtpRepository.deleteByUser_Id(user.getId());

        PasswordResetOtp passwordResetOtp = new PasswordResetOtp();

        passwordResetOtp.setUser(user);
        passwordResetOtp.setOtpHash(otpService.hashOtp(otp));
        passwordResetOtp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        passwordResetOtp.setAttempts(0);
        passwordResetOtp.setUsed(false);

        passwordResetOtpRepository.save(passwordResetOtp);

        // Send OTP to registered email.
        emailService.sendOtpEmail(user.getEmail(), otp);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidOtpException("Invalid or expired OTP."));

        PasswordResetOtp resetOtp = passwordResetOtpRepository
                .findTopByUser_IdAndUsedFalseOrderByCreatedAtDesc(user.getId())
                .orElseThrow(() -> new InvalidOtpException("Invalid or expired OTP."));

        // Check OTP expiry.
        if (resetOtp.getExpiresAt().isBefore(LocalDateTime.now())) {
            resetOtp.setUsed(true);
            passwordResetOtpRepository.save(resetOtp);

            throw new InvalidOtpException("OTP has expired. Please request a new OTP.");
        }

        // Maximum 5 verification attempts.
        if (resetOtp.getAttempts() >= 5) {
            resetOtp.setUsed(true);
            passwordResetOtpRepository.save(resetOtp);

            throw new InvalidOtpException("Maximum OTP attempts exceeded. Request a new OTP.");
        }

        // Verify OTP.
        if (!passwordEncoder.matches(request.getOtp(), resetOtp.getOtpHash())) {

            resetOtp.setAttempts(resetOtp.getAttempts() + 1);
            passwordResetOtpRepository.save(resetOtp);

            throw new InvalidOtpException("Invalid OTP. Please try again.");
        }

        // Update password using BCrypt.
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Prevent OTP reuse.
        resetOtp.setUsed(true);
        passwordResetOtpRepository.save(resetOtp);
    }
	
	@Override
	public LoginResponse googleLogin(GoogleLoginRequest request) {

	    // Verify Google ID token
	    GoogleIdToken.Payload payload =
	            googleTokenService.verifyToken(request.getIdToken());

	    String email = payload.getEmail().toLowerCase().trim();
	    String fullName = (String) payload.get("name");

	    // Check whether the customer already exists
	    User user = userRepository.findByEmail(email).orElse(null);

	    if (user == null) {

	        // Mobile number is required for a new customer
	        if (request.getMobileNumber() == null
	                || request.getMobileNumber().isBlank()) {

	            throw new IllegalArgumentException(
	                    "Mobile number is required to create a new Google account."
	            );
	        }

	        // Prevent duplicate mobile numbers
	        if (userRepository.existsByMobileNumber(request.getMobileNumber())) {
	            throw new DuplicateResourceException(
	                    "Mobile number is already registered."
	            );
	        }

	        // Create a new Google customer
	        user = new User();

	        user.setFullName(fullName);
	        user.setEmail(email);
	        user.setMobileNumber(request.getMobileNumber());

	        // Generate an unknown password for Google-only accounts
	        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));

	        user.setEmailVerified(true);
	        user.setAccountStatus("ACTIVE");
	        user.setCreatedAt(java.time.LocalDateTime.now());
	        user.setUpdatedAt(java.time.LocalDateTime.now());

	        user = userRepository.save(user);

	    } else {

	        // Check existing account status
	        if (!"ACTIVE".equals(user.getAccountStatus())) {
	            throw new IllegalStateException(
	                    "Your account is not active."
	            );
	        }

	        if (!user.isEmailVerified()) {
	            throw new IllegalStateException(
	                    "Please verify your email before logging in."
	            );
	        }
	    }

	    // Generate JWT
	    String token = jwtService.generateToken(user.getEmail());

	    // Prepare login response
	    LoginResponse response = new LoginResponse();

	    response.setUserId(user.getId());
	    response.setFullName(user.getFullName());
	    response.setEmail(user.getEmail());
	    response.setAccessToken(token);
	    response.setTokenType("Bearer");
	    response.setExpiresIn(86400L);
	    response.setMessage("Google login successful.");

	    return response;
	}
}