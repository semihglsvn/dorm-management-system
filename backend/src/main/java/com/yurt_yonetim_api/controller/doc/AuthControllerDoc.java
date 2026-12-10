package com.yurt_yonetim_api.controller.doc;

import com.yurt_yonetim_api.dto.AuthResponse;
import com.yurt_yonetim_api.dto.ChangePasswordRequest;
import com.yurt_yonetim_api.dto.ForgotPasswordRequest;
import com.yurt_yonetim_api.dto.LoginRequest;
import com.yurt_yonetim_api.dto.MessageResponse;
import com.yurt_yonetim_api.dto.ResetPasswordRequest;
import com.yurt_yonetim_api.dto.UserCreateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Authentication", description = "Login, registration, password updates, and password recovery")
public interface AuthControllerDoc {

    @Operation(
            summary = "Register user",
            description = "Registers a new user account and returns authentication details."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered"),
            @ApiResponse(responseCode = "400", description = "Invalid registration data"),
            @ApiResponse(responseCode = "409", description = "Username or email already exists")
    })
    ResponseEntity<AuthResponse> register(@Valid @RequestBody UserCreateRequest request);

    @Operation(
            summary = "Sign in",
            description = "Authenticates using username, email, or student number and returns a JWT token."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authenticated"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request);

    @Operation(
            summary = "Change password",
            description = "Updates the authenticated user's password after verifying the current password."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password updated"),
            @ApiResponse(responseCode = "400", description = "Current password mismatch or weak new password"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    ResponseEntity<MessageResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @Parameter(hidden = true) Authentication authentication
    );

    @Operation(
            summary = "Request password reset code",
            description = "Initiates password recovery by sending a reset code if a matching account exists."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reset request processed")
    })
    ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request);

    @Operation(
            summary = "Reset password with code",
            description = "Resets account password using a valid reset token/code."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password reset successful"),
            @ApiResponse(responseCode = "400", description = "Invalid or expired reset code")
    })
    ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request);
}