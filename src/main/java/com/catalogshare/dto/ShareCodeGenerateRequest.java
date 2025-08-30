package com.catalogshare.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ShareCodeGenerateRequest {
    
    @NotNull(message = "Catalog ID is required")
    private Long catalogId;
    
    @Min(value = 1, message = "Expiry hours must be at least 1")
    private Integer expiryHours = 48;
    
    @Min(value = 1, message = "Max views must be at least 1")
    private Integer maxViews = 100;
    
    public ShareCodeGenerateRequest() {}
    
    public Long getCatalogId() {
        return catalogId;
    }
    
    public void setCatalogId(Long catalogId) {
        this.catalogId = catalogId;
    }
    
    public Integer getExpiryHours() {
        return expiryHours;
    }
    
    public void setExpiryHours(Integer expiryHours) {
        this.expiryHours = expiryHours;
    }
    
    public Integer getMaxViews() {
        return maxViews;
    }
    
    public void setMaxViews(Integer maxViews) {
        this.maxViews = maxViews;
    }
}