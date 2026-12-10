package com.yurt_yonetim_api.service;

import com.yurt_yonetim_api.dto.ChangePasswordRequest;
import com.yurt_yonetim_api.dto.ForgotPasswordRequest;
import com.yurt_yonetim_api.dto.ResetPasswordRequest;
import com.yurt_yonetim_api.exception.BusinessRuleException;
import com.yurt_yonetim_api.exception.InvalidCredentialsException;
import com.yurt_yonetim_api.exception.ResourceNotFoundException;
import com.yurt_yonetim_api.model.BaseUser;
import com.yurt_yonetim_api.model.PasswordResetToken;
import com.yurt_yonetim_api.repository.BaseUserRepository;
import com.yurt_yonetim_api.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PasswordRecoveryService {

    private static final long OTP_EXPIRATION_MINUTES = 10;
    private static final int OTP_LENGTH = 6;
    private static final String OTP_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final BaseUserRepository baseUserRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailNotificationService mailNotificationService;

    @Transactional
    public void changePassword(String requesterUsername, ChangePasswordRequest request) {
        BaseUser user = baseUserRepository.findByUsername(requesterUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + requesterUsername));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password is incorrect.");
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("New password must be different from the current password.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        baseUserRepository.save(user);
    }

    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        String key = request.identifier().trim();
        Optional<BaseUser> userOpt = baseUserRepository.findByUsernameOrEmail(key, key.toLowerCase());

        if (userOpt.isEmpty()) {
            return;
        }

        BaseUser user = userOpt.get();
        tokenRepository.deleteByUserId(user.getId());

        String otpCode = generateSixCharOtp();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(otpCode);
        resetToken.setUser(user);
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRATION_MINUTES));
        tokenRepository.save(resetToken);

        mailNotificationService.sendPasswordResetToken(
                user.getEmail(),
                user.getDisplayName(),
                otpCode
        );
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String normalizedCode = request.token().trim().toUpperCase();

        PasswordResetToken resetToken = tokenRepository.findByToken(normalizedCode)
                .orElseThrow(() -> new BusinessRuleException("Invalid or expired reset code."));

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(resetToken);
            throw new BusinessRuleException("This reset code has expired.");
        }

        BaseUser user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        baseUserRepository.save(user);

        tokenRepository.delete(resetToken);
    }

    private String generateSixCharOtp() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(OTP_LENGTH);
        for (int i = 0; i < OTP_LENGTH; i++) {
            sb.append(OTP_CHARS.charAt(random.nextInt(OTP_CHARS.length())));
        }
        return sb.toString();
    }
}