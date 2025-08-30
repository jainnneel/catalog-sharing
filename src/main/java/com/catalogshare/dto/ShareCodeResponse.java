package com.catalogshare.dto;

import java.time.LocalDateTime;

public class ShareCodeResponse {
    
    private Long id;
    private String code;
    private Long catalogId;
    private String catalogName;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Integer maxViews;
    private Integer viewCount;
    private Boolean isActive;
    private String whatsappShareLink;
    
    public ShareCodeResponse() {}
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public Long getCatalogId() {
        return catalogId;
    }
    
    public void setCatalogId(Long catalogId) {
        this.catalogId = catalogId;
    }
    
    public String getCatalogName() {
        return catalogName;
    }
    
    public void setCatalogName(String catalogName) {
        this.catalogName = catalogName;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public Integer getMaxViews() {
        return maxViews;
    }
    
    public void setMaxViews(Integer maxViews) {
        this.maxViews = maxViews;
    }
    
    public Integer getViewCount() {
        return viewCount;
    }
    
    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public String getWhatsappShareLink() {
        return whatsappShareLink;
    }
    
    public void setWhatsappShareLink(String whatsappShareLink) {
        this.whatsappShareLink = whatsappShareLink;
    }
}