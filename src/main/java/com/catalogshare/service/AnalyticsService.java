package com.catalogshare.service;

import com.catalogshare.dto.CatalogAnalyticsResponse;
import com.catalogshare.dto.ShareCodeAnalyticsResponse;
import com.catalogshare.entity.AccessLog;
import com.catalogshare.entity.Catalog;
import com.catalogshare.entity.ShareCode;
import com.catalogshare.exception.CatalogNotFoundException;
import com.catalogshare.exception.UnauthorizedAccessException;
import com.catalogshare.repository.AccessLogRepository;
import com.catalogshare.repository.CatalogRepository;
import com.catalogshare.repository.ShareCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private CatalogRepository catalogRepository;

    @Autowired
    private ShareCodeRepository shareCodeRepository;

    @Autowired
    private AccessLogRepository accessLogRepository;

    public CatalogAnalyticsResponse getCatalogAnalytics(Long catalogId, Long sellerId) {
        Catalog catalog = catalogRepository.findById(catalogId)
                .orElseThrow(() -> new CatalogNotFoundException("Catalog not found"));

        if (!catalog.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedAccessException("You don't have access to this catalog");
        }

        CatalogAnalyticsResponse response = new CatalogAnalyticsResponse();
        response.setCatalogId(catalogId);
        response.setCatalogName(catalog.getName());

        // Basic stats
        long totalViews = accessLogRepository.countByCatalog(catalog);
        long uniqueDevices = accessLogRepository.countUniqueDevicesByCatalog(catalog);
        long uniqueBuyers = accessLogRepository.countUniqueBuyersByCatalog(catalog);

        response.setTotalViews(totalViews);
        response.setUniqueDevices(uniqueDevices);
        response.setUniqueBuyers(uniqueBuyers);

        // Recent activity (last 30 days)
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<AccessLog> recentActivity = accessLogRepository.findByCatalogAndDateRange(
            catalog, thirtyDaysAgo, LocalDateTime.now()
        );
        response.setRecentViews((long) recentActivity.size());

        // Page view distribution
        Map<Integer, Long> pageViews = recentActivity.stream()
            .filter(log -> log.getPageNumber() != null)
            .collect(Collectors.groupingBy(
                AccessLog::getPageNumber,
                Collectors.counting()
            ));
        response.setPageViewDistribution(pageViews);

        // Share codes for this catalog
        List<ShareCode> shareCodes = shareCodeRepository.findByCatalogOrderByCreatedAtDesc(catalog);
        response.setActiveShareCodes(shareCodes.stream()
            .filter(ShareCode::isValid)
            .count());
        response.setTotalShareCodes((long) shareCodes.size());

        // Recent access logs (latest 10)
        Pageable pageable = PageRequest.of(0, 10);
        Page<AccessLog> recentLogs = accessLogRepository.findByCatalogOrderByAccessedAtDesc(catalog, pageable);
        response.setRecentAccessLogs(recentLogs.getContent().stream()
            .map(this::mapAccessLogToDto)
            .collect(Collectors.toList()));

        return response;
    }

    public ShareCodeAnalyticsResponse getShareCodeAnalytics(String code, Long sellerId) {
        ShareCode shareCode = shareCodeRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Share code not found"));

        if (!shareCode.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedAccessException("You don't have access to this share code");
        }

        ShareCodeAnalyticsResponse response = new ShareCodeAnalyticsResponse();
        response.setCode(code);
        response.setCatalogName(shareCode.getCatalog().getName());
        response.setCreatedAt(shareCode.getCreatedAt());
        response.setExpiresAt(shareCode.getExpiresAt());
        response.setMaxViews(shareCode.getMaxViews());
        response.setViewCount(shareCode.getViewCount());
        response.setIsActive(shareCode.getIsActive());

        // Usage stats
        long totalAccesses = accessLogRepository.countByShareCode(shareCode);
        response.setTotalAccesses(totalAccesses);

        // Recent activity (last 7 days)
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<AccessLog> recentActivity = accessLogRepository.findByShareCodeAndDateRange(
            shareCode, sevenDaysAgo, LocalDateTime.now()
        );
        response.setRecentAccesses((long) recentActivity.size());

        // Daily usage pattern
        Map<String, Long> dailyUsage = recentActivity.stream()
            .collect(Collectors.groupingBy(
                log -> log.getAccessedAt().toLocalDate().toString(),
                Collectors.counting()
            ));
        response.setDailyUsagePattern(dailyUsage);

        // Recent access logs (latest 20)
        Pageable pageable = PageRequest.of(0, 20);
        Page<AccessLog> recentLogs = accessLogRepository.findByShareCodeOrderByAccessedAtDesc(shareCode, pageable);
        response.setRecentAccessLogs(recentLogs.getContent().stream()
            .map(this::mapAccessLogToDto)
            .collect(Collectors.toList()));

        return response;
    }

    private CatalogAnalyticsResponse.AccessLogDto mapAccessLogToDto(AccessLog accessLog) {
        CatalogAnalyticsResponse.AccessLogDto dto = new CatalogAnalyticsResponse.AccessLogDto();
        dto.setAccessedAt(accessLog.getAccessedAt());
        dto.setAction(accessLog.getAction().toString());
        dto.setPageNumber(accessLog.getPageNumber());
        dto.setBuyerPhone(accessLog.getBuyerPhone());
        dto.setDeviceId(accessLog.getDeviceId());
        dto.setIpAddress(accessLog.getIpAddress());
        return dto;
    }
}