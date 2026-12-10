package com.yurt_yonetim_api.controller;

import com.yurt_yonetim_api.controller.doc.AuthControllerDoc;
import com.yurt_yonetim_api.dto.AuthResponse;
import com.yurt_yonetim_api.dto.ChangePasswordRequest;
import com.yurt_yonetim_api.dto.ForgotPasswordRequest;
import com.yurt_yonetim_api.dto.LoginRequest;
import com.yurt_yonetim_api.dto.MessageResponse;
import com.yurt_yonetim_api.dto.ResetPasswordRequest;
import com.yurt_yonetim_api.dto.UserCreateRequest;
import com.yurt_yonetim_api.service.AuthService;
import com.yurt_yonetim_api.service.PasswordRecoveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController implements AuthControllerDoc {

    private final AuthService authService;
    private final PasswordRecoveryService passwordRecoveryService;

    @Override
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerUser(request));
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Override
    @PutMapping("/change-password")
    public ResponseEntity<MessageResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        passwordRecoveryService.changePassword(authentication.getName(), request);
        return ResponseEntity.ok(new MessageResponse("Password updated successfully."));
    }

    @Override
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        passwordRecoveryService.requestPasswordReset(request);
        return ResponseEntity.ok(
                new MessageResponse("If an account matches the provided identifier, a 6-character reset code has been sent.")
        );
    }

    @Override
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        passwordRecoveryService.resetPassword(request);
        return ResponseEntity.ok(new MessageResponse("Password reset successful."));
    }
}