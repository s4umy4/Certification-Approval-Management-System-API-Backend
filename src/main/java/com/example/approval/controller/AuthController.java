package com.example.approval.controller;

import com.example.approval.dto.auth.LoginRequestDto;
import com.example.approval.dto.auth.LoginResponseDto;
import com.example.approval.dto.auth.RegisterRequestDto;
import com.example.approval.dto.common.ApiResponse;
import com.example.approval.dto.user.UserResponseDto;
import com.example.approval.mapper.DtoMapper;
import com.example.approval.model.User;
import com.example.approval.security.JwtService;
import com.example.approval.security.UserPrincipal;
import com.example.approval.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDto>> register(@Valid @RequestBody RegisterRequestDto dto) {
        User user = authService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", DtoMapper.user(user)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(@Valid @RequestBody LoginRequestDto dto) {
        User user = authService.login(dto);
        String token = jwtService.generateToken(user);
        LoginResponseDto body = new LoginResponseDto(token, "Bearer", jwtService.getExpirationMs(), DtoMapper.user(user));
        return ResponseEntity.ok(ApiResponse.success("Login successful", body));
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<UserResponseDto>> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Current user", DtoMapper.user(principal.getUser())));
    }
}
