package com.catalogshare.controller;

import com.catalogshare.dto.CatalogAnalyticsResponse;
import com.catalogshare.dto.ShareCodeAnalyticsResponse;
import com.catalogshare.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/catalog/{catalogId}")
    public ResponseEntity<?> getCatalogAnalytics(@PathVariable Long catalogId,
                                               Authentication authentication) {
        try {
            Long sellerId = (Long) authentication.getPrincipal();
            CatalogAnalyticsResponse analytics = analyticsService.getCatalogAnalytics(catalogId, sellerId);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to fetch catalog analytics: " + e.getMessage()));
        }
    }

    @GetMapping("/share-code/{code}")
    public ResponseEntity<?> getShareCodeAnalytics(@PathVariable String code,
                                                 Authentication authentication) {
        try {
            Long sellerId = (Long) authentication.getPrincipal();
            ShareCodeAnalyticsResponse analytics = analyticsService.getShareCodeAnalytics(code, sellerId);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to fetch share code analytics: " + e.getMessage()));
        }
    }
}