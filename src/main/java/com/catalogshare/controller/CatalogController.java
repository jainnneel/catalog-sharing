package com.catalogshare.controller;

import com.catalogshare.dto.CatalogRequest;
import com.catalogshare.dto.CatalogResponse;
import com.catalogshare.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalogs")
public class CatalogController {

    @Autowired
    private CatalogService catalogService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadCatalog(@Valid @RequestBody CatalogRequest request, 
                                          Authentication authentication) {
        try {
            Long sellerId = (Long) authentication.getPrincipal();
            CatalogResponse response = catalogService.uploadCatalog(request, sellerId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to upload catalog: " + e.getMessage()));
        }
    }

    @GetMapping("/list")
    public ResponseEntity<?> listCatalogs(Authentication authentication) {
        try {
            Long sellerId = (Long) authentication.getPrincipal();
            List<CatalogResponse> catalogs = catalogService.getSellerCatalogs(sellerId);
            return ResponseEntity.ok(catalogs);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Failed to fetch catalogs: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCatalog(@PathVariable Long id, Authentication authentication) {
        try {
            Long sellerId = (Long) authentication.getPrincipal();
            CatalogResponse catalog = catalogService.getCatalog(id, sellerId);
            return ResponseEntity.ok(catalog);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to fetch catalog: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCatalog(@PathVariable Long id, Authentication authentication) {
        try {
            Long sellerId = (Long) authentication.getPrincipal();
            catalogService.deleteCatalog(id, sellerId);
            return ResponseEntity.ok(Map.of("message", "Catalog deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to delete catalog: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}/access")
    public ResponseEntity<?> updateCatalogAccess(@PathVariable Long id, 
                                                @RequestBody Map<String, Boolean> request,
                                                Authentication authentication) {
        try {
            Long sellerId = (Long) authentication.getPrincipal();
            Boolean hasReadAccess = request.get("hasReadAccess");
            
            if (hasReadAccess == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "hasReadAccess field is required"));
            }
            
            CatalogResponse response = catalogService.updateCatalogAccess(id, sellerId, hasReadAccess);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to update catalog access: " + e.getMessage()));
        }
    }
}