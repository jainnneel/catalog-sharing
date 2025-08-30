package com.catalogshare.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ShareCodeAnalyticsResponse {
    
    private String code;
    private String catalogName;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Integer maxViews;
    private Integer viewCount;
    private Boolean isActive;
    private Long totalAccesses;
    private Long recentAccesses;
    private Map<String, Long> dailyUsagePattern;
    private List<CatalogAnalyticsResponse.AccessLogDto> recentAccessLogs;
    
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    
    public String getCatalogName() { return catalogName; }
    public void setCatalogName(String catalogName) { this.catalogName = catalogName; }
    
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
    
    public Long getTotalAccesses() { return totalAccesses; }
    public void setTotalAccesses(Long totalAccesses) { this.totalAccesses = totalAccesses; }
    
    public Long getRecentAccesses() { return recentAccesses; }
    public void setRecentAccesses(Long recentAccesses) { this.recentAccesses = recentAccesses; }
    
    public Map<String, Long> getDailyUsagePattern() { return dailyUsagePattern; }
    public void setDailyUsagePattern(Map<String, Long> dailyUsagePattern) { this.dailyUsagePattern = dailyUsagePattern; }
    
    public List<CatalogAnalyticsResponse.AccessLogDto> getRecentAccessLogs() { return recentAccessLogs; }
    public void setRecentAccessLogs(List<CatalogAnalyticsResponse.AccessLogDto> recentAccessLogs) { this.recentAccessLogs = recentAccessLogs; }
}