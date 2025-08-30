package com.catalogshare.controller;

import com.catalogshare.dto.AuthResponse;
import com.catalogshare.dto.RefreshTokenRequest;
import com.catalogshare.entity.Seller;
import com.catalogshare.service.GoogleOAuthService;
import com.catalogshare.service.JwtTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private GoogleOAuthService googleOAuthService;

    @Autowired
    private JwtTokenService jwtTokenService;

    @GetMapping("/google/url")
    public ResponseEntity<?> getGoogleAuthUrl() {
        try {
            String authUrl = googleOAuthService.getAuthorizationUrl();
            return ResponseEntity.ok(Map.of("authUrl", authUrl));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to generate auth URL: " + e.getMessage()));
        }
    }

    @PostMapping("/google/callback")
    public ResponseEntity<?> googleAuthCallback(@RequestBody Map<String, String> request) {
        try {
            String authorizationCode = request.get("code");
            if (authorizationCode == null || authorizationCode.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Authorization code is required"));
            }

            Seller seller = googleOAuthService.authenticateUser(authorizationCode);
            String jwtToken = jwtTokenService.generateToken(seller.getId());

            AuthResponse response = new AuthResponse();
            response.setToken(jwtToken);
            response.setSeller(seller);

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Authentication failed: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            String refreshToken = request.getRefreshToken();
            if (refreshToken == null || refreshToken.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Refresh token is required"));
            }

            String newAccessToken = googleOAuthService.refreshAccessToken(refreshToken);
            
            return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
        } catch (IOException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Token refresh failed: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }
}