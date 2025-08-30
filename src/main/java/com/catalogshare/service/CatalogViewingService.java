package com.catalogshare.service;

import com.catalogshare.dto.CatalogMetadataResponse;
import com.catalogshare.entity.*;
import com.catalogshare.repository.AccessLogRepository;
import com.catalogshare.repository.BuyerSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class CatalogViewingService {

    @Autowired
    private BuyerSessionRepository buyerSessionRepository;

    @Autowired
    private AccessLogRepository accessLogRepository;

    @Autowired
    private GoogleDriveService googleDriveService;

    @Autowired
    private PDFProcessingService pdfProcessingService;

    @Autowired
    private WatermarkService watermarkService;

    public CatalogMetadataResponse getCatalogMetadata(String sessionToken) {
        BuyerSession session = validateSession(sessionToken);
        Catalog catalog = session.getShareCode().getCatalog();
        
        // Update last accessed time
        buyerSessionRepository.updateLastAccessedAt(session.getId(), LocalDateTime.now());
        
        CatalogMetadataResponse response = new CatalogMetadataResponse();
        response.setCatalogName(catalog.getName());
        response.setPageCount(catalog.getPageCount());
        response.setSellerBusinessName(session.getShareCode().getSeller().getBusinessName());
        response.setFileType(catalog.getFileType());
        
        return response;
    }

    public byte[] getPageContent(String sessionToken, int pageNumber) throws IOException {
        BuyerSession session = validateSession(sessionToken);
        Catalog catalog = session.getShareCode().getCatalog();
        Seller seller = catalog.getSeller();
        
        // Validate page number
        if (pageNumber < 1 || pageNumber > catalog.getPageCount()) {
            throw new IllegalArgumentException("Invalid page number");
        }
        
        // Update last accessed time
        buyerSessionRepository.updateLastAccessedAt(session.getId(), LocalDateTime.now());
        
        // Log page access
        AccessLog accessLog = new AccessLog();
        accessLog.setCatalog(catalog);
        accessLog.setShareCode(session.getShareCode());
        accessLog.setBuyerSession(session);
        accessLog.setPageNumber(pageNumber);
        accessLog.setAction(AccessLog.ActionType.VIEW_PAGE);
        accessLogRepository.save(accessLog);
        
        // Get page content from Google Drive
        byte[] pageContent = getPageFromDrive(catalog, seller, pageNumber);
        
        // Apply watermark
        String buyerPhone = session.getBuyerPhone();
        String sellerBusinessName = seller.getBusinessName();
        
        return watermarkService.addWatermark(pageContent, buyerPhone, sellerBusinessName);
    }

    private byte[] getPageFromDrive(Catalog catalog, Seller seller, int pageNumber) throws IOException {
        if (catalog.getFileType() == Catalog.FileType.PDF) {
            // Get PDF content and extract specific page
            byte[] pdfContent = googleDriveService.getFileContent(catalog.getDriveFileId(), seller);
            return pdfProcessingService.getPageAsImage(pdfContent, pageNumber - 1); // Convert to 0-based index
        } else if (catalog.getFileType() == Catalog.FileType.IMAGE_COLLECTION) {
            // For single images, just return the image
            return googleDriveService.getFileContent(catalog.getDriveFileId(), seller);
        } else {
            throw new UnsupportedOperationException("Unsupported file type: " + catalog.getFileType());
        }
    }

    private BuyerSession validateSession(String sessionToken) {
        Optional<BuyerSession> sessionOpt = buyerSessionRepository.findValidSession(
            sessionToken, LocalDateTime.now()
        );
        
        if (sessionOpt.isEmpty()) {
            throw new RuntimeException("Invalid or expired session");
        }
        
        BuyerSession session = sessionOpt.get();
        ShareCode shareCode = session.getShareCode();
        
        if (!shareCode.isValid()) {
            throw new RuntimeException("Share code is expired or view limit reached");
        }
        
        Catalog catalog = shareCode.getCatalog();
        if (!catalog.getHasReadAccess()) {
            throw new RuntimeException("Catalog access is currently disabled");
        }
        
        return session;
    }
}