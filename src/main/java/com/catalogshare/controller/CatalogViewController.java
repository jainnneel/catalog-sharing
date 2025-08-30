package com.catalogshare.controller;

import com.catalogshare.dto.CatalogMetadataResponse;
import com.catalogshare.service.CatalogViewingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/view")
public class CatalogViewController {

    @Autowired
    private CatalogViewingService catalogViewingService;

    @GetMapping("/{sessionToken}/metadata")
    public ResponseEntity<?> getCatalogMetadata(@PathVariable String sessionToken) {
        try {
            CatalogMetadataResponse metadata = catalogViewingService.getCatalogMetadata(sessionToken);
            return ResponseEntity.ok(metadata);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to fetch catalog metadata: " + e.getMessage()));
        }
    }

    @GetMapping("/{sessionToken}/page/{pageNumber}")
    public ResponseEntity<?> getPage(@PathVariable String sessionToken, 
                                   @PathVariable int pageNumber) {
        try {
            byte[] pageContent = catalogViewingService.getPageContent(sessionToken, pageNumber);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentLength(pageContent.length);
            
            // Prevent caching and downloading
            headers.setCacheControl("no-cache, no-store, must-revalidate");
            headers.setPragma("no-cache");
            headers.setExpires(0);
            headers.set("Content-Disposition", "inline; filename=\"page-" + pageNumber + ".png\"");
            headers.set("X-Content-Type-Options", "nosniff");
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(pageContent);
                
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Failed to fetch page: " + e.getMessage()));
        }
    }
}