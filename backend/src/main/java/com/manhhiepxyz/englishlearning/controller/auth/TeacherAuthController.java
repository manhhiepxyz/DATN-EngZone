package com.manhhiepxyz.englishlearning.controller.auth;

import com.manhhiepxyz.englishlearning.dto.user.request.*;
import com.manhhiepxyz.englishlearning.dto.user.response.AuthResponse;
import com.manhhiepxyz.englishlearning.dto.user.response.*;
import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.dto.CustomApiResponse;
import com.manhhiepxyz.englishlearning.service.user.AuthService;
import com.manhhiepxyz.englishlearning.util.IpUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth/teacher")
@RequiredArgsConstructor
@Tag(name = "Teacher Authentication", description = "APIs for teacher authentication and account management")
public class TeacherAuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Teacher login", description = "Authenticate teacher and return JWT token")
    public ResponseEntity<CustomApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        String ipAddress = IpUtil.getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        AuthResponse authResponse = authService.loginTeacher(request, ipAddress, userAgent);
        return ResponseEntity.ok(CustomApiResponse.success(authResponse, "Đăng nhập thành công!"));
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new teacher account", description = "Create a new teacher account (Admin only)")
    public ResponseEntity<CustomApiResponse<Map<String, Object>>> createTeacher(@Valid @RequestBody RegisterRequest request) {
        User createdTeacher = authService.createTeacherAccount(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getFullName());

        return ResponseEntity.ok(CustomApiResponse.success(
                Map.of(
                        "id", createdTeacher.getId(),
                        "username", createdTeacher.getUsername(),
                        "email", createdTeacher.getEmail(),
                        "fullName", createdTeacher.getFullName(),
                        "role", createdTeacher.getRole().name()
                ),
                "Tạo tài khoản Teacher thành công!"));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Send password reset OTP", description = "Send OTP code for password reset")
    public ResponseEntity<CustomApiResponse<String>> forgotPassword(
            @Valid @RequestBody OtpRequest request,
            HttpServletRequest httpRequest) {
        authService.sendPasswordResetOtp(request.getEmail(), IpUtil.getClientIpAddress(httpRequest));
        return ResponseEntity.ok(CustomApiResponse.success("Mã OTP đặt lại mật khẩu đã được gửi đến email!"));
    }

    @PostMapping("/verify-reset-password")
    @Operation(summary = "Verify password reset OTP", description = "Verify OTP code for password reset process")
    public ResponseEntity<CustomApiResponse<String>> verifyResetPassword(@Valid @RequestBody VerifyOtpRequest request) {
        authService.verifyPasswordResetOtp(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(CustomApiResponse.success("Xác thực OTP thành công!"));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password", description = "Reset teacher password using verified OTP")
    public ResponseEntity<CustomApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getEmail(), request.getNewPassword());
        return ResponseEntity.ok(CustomApiResponse.success("Đặt lại mật khẩu thành công!"));
    }

    @PostMapping("/logout")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Teacher logout", description = "Logout teacher by invalidating the JWT token")
    public ResponseEntity<CustomApiResponse<String>> logout(@RequestHeader("Authorization") String authHeader) {
        authService.logout(authHeader.substring(7));
        return ResponseEntity.ok(CustomApiResponse.success("Đăng xuất thành công!"));
    }

    @PostMapping("/logout-all")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Teacher logout from all devices", description = "Logout teacher from all devices")
    public ResponseEntity<CustomApiResponse<String>> logoutAll(@RequestAttribute("userId") Long userId) {
        authService.logoutAllSessions(userId);
        return ResponseEntity.ok(CustomApiResponse.success("Đã đăng xuất tất cả thiết bị!"));
    }
}