package com.manhhiepxyz.englishlearning.controller.auth;

import com.manhhiepxyz.englishlearning.dto.user.request.*;
import com.manhhiepxyz.englishlearning.dto.user.response.AuthResponse;
import com.manhhiepxyz.englishlearning.dto.user.response.*;
import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.service.user.AuthService;
import com.manhhiepxyz.englishlearning.util.IpUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth/user")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "APIs for user authentication, registration, and account management")
public class UserAuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account and send verification OTP to email")
    public ResponseEntity<CustomApiResponse<String>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {
        authService.registerUser(request, IpUtil.getClientIpAddress(httpRequest));
        return ResponseEntity.ok(CustomApiResponse.success(
                "Tài khoản đã được tạo thành công! Mã OTP đã được gửi đến email " + request.getEmail()));
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    public ResponseEntity<CustomApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        String ipAddress = IpUtil.getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        AuthResponse authResponse = authService.loginUser(request, ipAddress, userAgent);
        return ResponseEntity.ok(CustomApiResponse.success(authResponse, "Đăng nhập thành công"));
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify email with OTP", description = "Verify user's email address using OTP code")
    public ResponseEntity<CustomApiResponse<String>> verifyEmail(@Valid @RequestBody VerifyOtpRequest request) {
        authService.verifyUserEmail(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(CustomApiResponse.success(
                "Xác thực email thành công! Bạn có thể đăng nhập ngay bây giờ."));
    }

    @PostMapping("/resend-verify-email")
    @Operation(summary = "Resend verification email", description = "Resend OTP code for email verification")
    public ResponseEntity<CustomApiResponse<String>> resendVerifyEmail(
            @Valid @RequestBody OtpRequest request,
            HttpServletRequest httpRequest) {
        authService.resendUserVerificationOtp(request.getEmail(), IpUtil.getClientIpAddress(httpRequest));
        return ResponseEntity.ok(CustomApiResponse.success(
                "Mã OTP mới đã được gửi đến email: " + request.getEmail()));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot password", description = "Send OTP code for password reset")
    public ResponseEntity<CustomApiResponse<String>> forgotPassword(
            @Valid @RequestBody OtpRequest request,
            HttpServletRequest httpRequest) {
        authService.sendPasswordResetOtp(request.getEmail(), IpUtil.getClientIpAddress(httpRequest));
        return ResponseEntity.ok(CustomApiResponse.success(
                "Mã OTP reset password đã được gửi đến email: " + request.getEmail()));
    }

    @PostMapping("/verify-reset-password")
    @Operation(summary = "Verify reset password OTP", description = "Verify OTP code for password reset process")
    public ResponseEntity<CustomApiResponse<String>> verifyResetPassword(@Valid @RequestBody VerifyOtpRequest request) {
        authService.verifyPasswordResetOtp(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(CustomApiResponse.success(
                "Xác thực OTP thành công! Bạn có thể đặt lại mật khẩu mới."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<CustomApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getEmail(), request.getNewPassword());
        return ResponseEntity.ok(CustomApiResponse.success(
                "Mật khẩu đã được đặt lại thành công! Bạn có thể đăng nhập với mật khẩu mới."));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout user", description = "Invalidate JWT token and logout user from current device")
    public ResponseEntity<CustomApiResponse<String>> logout(@RequestHeader("Authorization") String authHeader) {
        authService.logout(authHeader.substring(7));
        return ResponseEntity.ok(CustomApiResponse.success("Đăng xuất thành công"));
    }

    @PostMapping("/logout-all")
    @Operation(summary = "Logout from all devices", description = "Invalidate all JWT tokens for the user across all devices")
    public ResponseEntity<CustomApiResponse<String>> logoutAll(@RequestAttribute("userId") Long userId) {
        authService.logoutAllSessions(userId);
        return ResponseEntity.ok(CustomApiResponse.success("Đã đăng xuất tất cả thiết bị"));
    }
}