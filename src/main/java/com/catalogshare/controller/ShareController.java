package com.catalogshare.controller;

import com.catalogshare.dto.ShareCodeGenerateRequest;
import com.catalogshare.dto.ShareCodeResponse;
import com.catalogshare.dto.ShareCodeVerifyRequest;
import com.catalogshare.dto.ShareCodeVerifyResponse;
import com.catalogshare.service.ShareCodeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/share")
public class ShareController {

    @Autowired
    private ShareCodeService shareCodeService;

    @PostMapping("/generate")
    public ResponseEntity<?> generateShareCode(@Valid @RequestBody ShareCodeGenerateRequest request,
                                             Authentication authentication) {
        try {
            Long sellerId = (Long) authentication.getPrincipal();
            ShareCodeResponse response = shareCodeService.generateShareCode(request, sellerId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to generate share code: " + e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyShareCode(@Valid @RequestBody ShareCodeVerifyRequest request,
                                           HttpServletRequest httpRequest) {
        try {
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            
            ShareCodeVerifyResponse response = shareCodeService.verifyCode(request, ipAddress, userAgent);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Verification failed: " + e.getMessage()));
        }
    }

    @GetMapping("/codes/{sellerId}")
    public ResponseEntity<?> getSellerShareCodes(@PathVariable Long sellerId,
                                                Authentication authentication) {
        try {
            Long authenticatedSellerId = (Long) authentication.getPrincipal();
            
            // Ensure seller can only view their own share codes
            if (!authenticatedSellerId.equals(sellerId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
            }
            
            List<ShareCodeResponse> shareCodes = shareCodeService.getSellerShareCodes(sellerId);
            return ResponseEntity.ok(shareCodes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Failed to fetch share codes: " + e.getMessage()));
        }
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }
}