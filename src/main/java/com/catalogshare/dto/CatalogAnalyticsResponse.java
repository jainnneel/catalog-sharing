package com.catalogshare.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class CatalogAnalyticsResponse {
    
    private Long catalogId;
    private String catalogName;
    private Long totalViews;
    private Long uniqueDevices;
    private Long uniqueBuyers;
    private Long recentViews;
    private Map<Integer, Long> pageViewDistribution;
    private Long activeShareCodes;
    private Long totalShareCodes;
    private List<AccessLogDto> recentAccessLogs;
    
    public static class AccessLogDto {
        private LocalDateTime accessedAt;
        private String action;
        private Integer pageNumber;
        private String buyerPhone;
        private String deviceId;
        private String ipAddress;
        
        public LocalDateTime getAccessedAt() { return accessedAt; }
        public void setAccessedAt(LocalDateTime accessedAt) { this.accessedAt = accessedAt; }
        
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        
        public Integer getPageNumber() { return pageNumber; }
        public void setPageNumber(Integer pageNumber) { this.pageNumber = pageNumber; }
        
        public String getBuyerPhone() { return buyerPhone; }
        public void setBuyerPhone(String buyerPhone) { this.buyerPhone = buyerPhone; }
        
        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
        
        public String getIpAddress() { return ipAddress; }
        public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    }
    
    // Getters and setters
    public Long getCatalogId() { return catalogId; }
    public void setCatalogId(Long catalogId) { this.catalogId = catalogId; }
    
    public String getCatalogName() { return catalogName; }
    public void setCatalogName(String catalogName) { this.catalogName = catalogName; }
    
    public Long getTotalViews() { return totalViews; }
    public void setTotalViews(Long totalViews) { this.totalViews = totalViews; }
    
    public Long getUniqueDevices() { return uniqueDevices; }
    public void setUniqueDevices(Long uniqueDevices) { this.uniqueDevices = uniqueDevices; }
    
    public Long getUniqueBuyers() { return uniqueBuyers; }
    public void setUniqueBuyers(Long uniqueBuyers) { this.uniqueBuyers = uniqueBuyers; }
    
    public Long getRecentViews() { return recentViews; }
    public void setRecentViews(Long recentViews) { this.recentViews = recentViews; }
    
    public Map<Integer, Long> getPageViewDistribution() { return pageViewDistribution; }
    public void setPageViewDistribution(Map<Integer, Long> pageViewDistribution) { this.pageViewDistribution = pageViewDistribution; }
    
    public Long getActiveShareCodes() { return activeShareCodes; }
    public void setActiveShareCodes(Long activeShareCodes) { this.activeShareCodes = activeShareCodes; }
    
    public Long getTotalShareCodes() { return totalShareCodes; }
    public void setTotalShareCodes(Long totalShareCodes) { this.totalShareCodes = totalShareCodes; }
    
    public List<AccessLogDto> getRecentAccessLogs() { return recentAccessLogs; }
    public void setRecentAccessLogs(List<AccessLogDto> recentAccessLogs) { this.recentAccessLogs = recentAccessLogs; }
}