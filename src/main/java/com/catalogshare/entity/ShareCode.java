package com.catalogshare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "share_codes", indexes = {
    @Index(name = "idx_share_code", columnList = "code", unique = true)
})
public class ShareCode {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = 6, max = 6)
    @Column(unique = true, nullable = false, length = 6)
    private String code;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catalog_id", nullable = false)
    private Catalog catalog;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Column(name = "max_views", nullable = false)
    private Integer maxViews = 100;
    
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "whatsapp_share_link", columnDefinition = "TEXT")
    private String whatsappShareLink;
    
    @OneToMany(mappedBy = "shareCode", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BuyerSession> buyerSessions;
    
    @OneToMany(mappedBy = "shareCode", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AccessLog> accessLogs;
    
    public ShareCode() {}
    
    public ShareCode(String code, Catalog catalog, Seller seller, Integer maxViews, LocalDateTime expiresAt) {
        this.code = code;
        this.catalog = catalog;
        this.seller = seller;
        this.maxViews = maxViews;
        this.expiresAt = expiresAt;
    }
    
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean isViewLimitReached() {
        return viewCount >= maxViews;
    }
    
    public boolean isValid() {
        return isActive && !isExpired() && !isViewLimitReached();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    
    public Catalog getCatalog() { return catalog; }
    public void setCatalog(Catalog catalog) { this.catalog = catalog; }
    
    public Seller getSeller() { return seller; }
    public void setSeller(Seller seller) { this.seller = seller; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    
    public Integer getMaxViews() { return maxViews; }
    public void setMaxViews(Integer maxViews) { this.maxViews = maxViews; }
    
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public String getWhatsappShareLink() { return whatsappShareLink; }
    public void setWhatsappShareLink(String whatsappShareLink) { this.whatsappShareLink = whatsappShareLink; }
    
    public List<BuyerSession> getBuyerSessions() { return buyerSessions; }
    public void setBuyerSessions(List<BuyerSession> buyerSessions) { this.buyerSessions = buyerSessions; }
    
    public List<AccessLog> getAccessLogs() { return accessLogs; }
    public void setAccessLogs(List<AccessLog> accessLogs) { this.accessLogs = accessLogs; }
}