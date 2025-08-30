package com.catalogshare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "access_logs", indexes = {
    @Index(name = "idx_catalog_id", columnList = "catalog_id"),
    @Index(name = "idx_share_code_id", columnList = "share_code_id"),
    @Index(name = "idx_accessed_at", columnList = "accessed_at")
})
public class AccessLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catalog_id", nullable = false)
    private Catalog catalog;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "share_code_id", nullable = false)
    private ShareCode shareCode;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_session_id")
    private BuyerSession buyerSession;
    
    @Column(name = "page_number")
    private Integer pageNumber;
    
    @Column(name = "action")
    @Enumerated(EnumType.STRING)
    private ActionType action;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;
    
    @Column(name = "device_id")
    private String deviceId;
    
    @Column(name = "buyer_phone")
    private String buyerPhone;
    
    @CreationTimestamp
    @Column(name = "accessed_at", nullable = false, updatable = false)
    private LocalDateTime accessedAt;
    
    public enum ActionType {
        VIEW_CATALOG, VIEW_PAGE, VERIFY_CODE, SESSION_CREATED
    }
    
    public AccessLog() {}
    
    public AccessLog(Catalog catalog, ShareCode shareCode, BuyerSession buyerSession, ActionType action) {
        this.catalog = catalog;
        this.shareCode = shareCode;
        this.buyerSession = buyerSession;
        this.action = action;
        if (buyerSession != null) {
            this.ipAddress = buyerSession.getIpAddress();
            this.userAgent = buyerSession.getUserAgent();
            this.deviceId = buyerSession.getDeviceId();
            this.buyerPhone = buyerSession.getBuyerPhone();
        }
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Catalog getCatalog() { return catalog; }
    public void setCatalog(Catalog catalog) { this.catalog = catalog; }
    
    public ShareCode getShareCode() { return shareCode; }
    public void setShareCode(ShareCode shareCode) { this.shareCode = shareCode; }
    
    public BuyerSession getBuyerSession() { return buyerSession; }
    public void setBuyerSession(BuyerSession buyerSession) { this.buyerSession = buyerSession; }
    
    public Integer getPageNumber() { return pageNumber; }
    public void setPageNumber(Integer pageNumber) { this.pageNumber = pageNumber; }
    
    public ActionType getAction() { return action; }
    public void setAction(ActionType action) { this.action = action; }
    
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    
    public String getBuyerPhone() { return buyerPhone; }
    public void setBuyerPhone(String buyerPhone) { this.buyerPhone = buyerPhone; }
    
    public LocalDateTime getAccessedAt() { return accessedAt; }
    public void setAccessedAt(LocalDateTime accessedAt) { this.accessedAt = accessedAt; }
}