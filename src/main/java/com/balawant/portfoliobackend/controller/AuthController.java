package com.balawant.portfoliobackend.controller;

import com.balawant.portfoliobackend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> req) {
        String mobile = req.get("mobileNumber");
        if (mobile == null || mobile.length() < 10) {
            return ResponseEntity.badRequest().body(Map.of("error", "Valid mobile number required"));
        }
        String msg = authService.sendOtp(mobile);
        return ResponseEntity.ok(Map.of("status", true, "message", msg));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> req) {
        try {
            String token = authService.verifyOtpAndLogin(req.get("mobileNumber"), req.get("otp"));
            return ResponseEntity.ok(Map.of("status", true, "token", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", false, "error", e.getMessage()));
        }
    }
}