package com.catalogshare.service;

import com.catalogshare.dto.ShareCodeGenerateRequest;
import com.catalogshare.dto.ShareCodeResponse;
import com.catalogshare.dto.ShareCodeVerifyRequest;
import com.catalogshare.dto.ShareCodeVerifyResponse;
import com.catalogshare.entity.*;
import com.catalogshare.exception.CatalogNotFoundException;
import com.catalogshare.exception.UnauthorizedAccessException;
import com.catalogshare.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ShareCodeService {

    @Autowired
    private ShareCodeRepository shareCodeRepository;

    @Autowired
    private CatalogRepository catalogRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private BuyerSessionRepository buyerSessionRepository;

    @Autowired
    private AccessLogRepository accessLogRepository;

    @Autowired
    private WhatsAppService whatsAppService;

    private static final String CODE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;
    private static final Random random = new Random();

    public ShareCodeResponse generateShareCode(ShareCodeGenerateRequest request, Long sellerId) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        Catalog catalog = catalogRepository.findById(request.getCatalogId())
                .orElseThrow(() -> new CatalogNotFoundException("Catalog not found"));

        if (!catalog.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedAccessException("You don't have access to this catalog");
        }

        if (!catalog.getHasReadAccess()) {
            throw new RuntimeException("Catalog access is disabled");
        }

        // Generate unique code
        String code = generateUniqueCode();
        
        // Calculate expiry time
        LocalDateTime expiresAt = null;
        if (request.getExpiryHours() != null && request.getExpiryHours() > 0) {
            expiresAt = LocalDateTime.now().plusHours(request.getExpiryHours());
        }

        // Create share code
        ShareCode shareCode = new ShareCode();
        shareCode.setCode(code);
        shareCode.setCatalog(catalog);
        shareCode.setSeller(seller);
        shareCode.setMaxViews(request.getMaxViews() != null ? request.getMaxViews() : 100);
        shareCode.setExpiresAt(expiresAt);

        // Generate WhatsApp share link
        String whatsappLink = whatsAppService.generateShareLink(code, catalog.getName(), seller.getBusinessName());
        shareCode.setWhatsappShareLink(whatsappLink);

        shareCode = shareCodeRepository.save(shareCode);

        return mapToResponse(shareCode);
    }

    public ShareCodeVerifyResponse verifyCode(ShareCodeVerifyRequest request, String ipAddress, String userAgent) {
        Optional<ShareCode> shareCodeOpt = shareCodeRepository.findActiveByCode(request.getCode());
        
        if (shareCodeOpt.isEmpty()) {
            throw new RuntimeException("Invalid or expired share code");
        }

        ShareCode shareCode = shareCodeOpt.get();
        
        if (!shareCode.isValid()) {
            throw new RuntimeException("Share code is expired or view limit reached");
        }

        Catalog catalog = shareCode.getCatalog();
        
        if (!catalog.getHasReadAccess()) {
            throw new RuntimeException("Catalog access is currently disabled");
        }

        // Create buyer session
        String sessionToken = UUID.randomUUID().toString();
        BuyerSession session = new BuyerSession();
        session.setSessionToken(sessionToken);
        session.setShareCode(shareCode);
        session.setDeviceId(request.getDeviceId());
        session.setBuyerPhone(request.getBuyerPhone());
        session.setIpAddress(ipAddress);
        session.setUserAgent(userAgent);
        
        session = buyerSessionRepository.save(session);

        // Log access
        AccessLog accessLog = new AccessLog();
        accessLog.setCatalog(catalog);
        accessLog.setShareCode(shareCode);
        accessLog.setBuyerSession(session);
        accessLog.setAction(AccessLog.ActionType.SESSION_CREATED);
        accessLogRepository.save(accessLog);

        // Increment view count
        shareCodeRepository.incrementViewCount(shareCode.getId());

        ShareCodeVerifyResponse response = new ShareCodeVerifyResponse();
        response.setSessionToken(sessionToken);
        response.setCatalogName(catalog.getName());
        response.setPageCount(catalog.getPageCount());
        response.setSellerBusinessName(shareCode.getSeller().getBusinessName());
        
        return response;
    }

    public List<ShareCodeResponse> getSellerShareCodes(Long sellerId) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        List<ShareCode> shareCodes = shareCodeRepository.findBySellerOrderByCreatedAtDesc(seller);
        return shareCodes.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private String generateUniqueCode() {
        String code;
        do {
            code = generateRandomCode();
        } while (shareCodeRepository.existsByCode(code));
        return code;
    }

    private String generateRandomCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_CHARACTERS.charAt(random.nextInt(CODE_CHARACTERS.length())));
        }
        return code.toString();
    }

    private ShareCodeResponse mapToResponse(ShareCode shareCode) {
        ShareCodeResponse response = new ShareCodeResponse();
        response.setId(shareCode.getId());
        response.setCode(shareCode.getCode());
        response.setCatalogId(shareCode.getCatalog().getId());
        response.setCatalogName(shareCode.getCatalog().getName());
        response.setCreatedAt(shareCode.getCreatedAt());
        response.setExpiresAt(shareCode.getExpiresAt());
        response.setMaxViews(shareCode.getMaxViews());
        response.setViewCount(shareCode.getViewCount());
        response.setIsActive(shareCode.getIsActive());
        response.setWhatsappShareLink(shareCode.getWhatsappShareLink());
        return response;
    }
}