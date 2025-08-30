package com.catalogshare.service;

import com.catalogshare.dto.CatalogRequest;
import com.catalogshare.dto.CatalogResponse;
import com.catalogshare.entity.Catalog;
import com.catalogshare.entity.Seller;
import com.catalogshare.exception.CatalogNotFoundException;
import com.catalogshare.exception.UnauthorizedAccessException;
import com.catalogshare.repository.CatalogRepository;
import com.catalogshare.repository.SellerRepository;
import com.google.api.services.drive.model.File;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CatalogService {

    @Autowired
    private CatalogRepository catalogRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private GoogleDriveService googleDriveService;

    @Autowired
    private PDFProcessingService pdfProcessingService;

    public CatalogResponse uploadCatalog(CatalogRequest request, Long sellerId) throws IOException {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        String driveFileId = request.getDriveFileId();

        // Check if catalog already exists
        if (catalogRepository.existsByDriveFileIdAndSeller(driveFileId, seller)) {
            throw new RuntimeException("Catalog already exists for this Drive file");
        }

        // Validate Drive access
        if (!googleDriveService.validateFileAccess(driveFileId, seller)) {
            throw new RuntimeException("Unable to access the specified Drive file");
        }

        // Get file metadata
        File driveFile = googleDriveService.getFileMetadata(driveFileId, seller);
        String mimeType = driveFile.getMimeType();
        String fileName = driveFile.getName();
        Long fileSize = driveFile.getSize();

        // Determine file type and page count
        Catalog.FileType fileType;
        Integer pageCount = 1;

        if (pdfProcessingService.isPDF(mimeType)) {
            fileType = Catalog.FileType.PDF;
            byte[] pdfContent = googleDriveService.getFileContent(driveFileId, seller);
            pageCount = pdfProcessingService.getPageCount(pdfContent);
        } else if (pdfProcessingService.isImage(mimeType)) {
            fileType = Catalog.FileType.IMAGE_COLLECTION;
            pageCount = 1;
        } else {
            throw new RuntimeException("Unsupported file type. Only PDF and image files are supported.");
        }

        // Create catalog
        Catalog catalog = new Catalog();
        catalog.setSeller(seller);
        catalog.setDriveFileId(driveFileId);
        catalog.setName(request.getName() != null ? request.getName() : fileName);
        catalog.setDescription(request.getDescription());
        catalog.setFileType(fileType);
        catalog.setPageCount(pageCount);
        catalog.setFileSize(fileSize);
        catalog.setMimeType(mimeType);

        catalog = catalogRepository.save(catalog);
        return mapToResponse(catalog);
    }

    public List<CatalogResponse> getSellerCatalogs(Long sellerId) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        List<Catalog> catalogs = catalogRepository.findBySellerOrderByUploadDateDesc(seller);
        return catalogs.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CatalogResponse getCatalog(Long catalogId, Long sellerId) {
        Catalog catalog = catalogRepository.findById(catalogId)
                .orElseThrow(() -> new CatalogNotFoundException("Catalog not found"));

        if (!catalog.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedAccessException("You don't have access to this catalog");
        }

        return mapToResponse(catalog);
    }

    public void deleteCatalog(Long catalogId, Long sellerId) {
        Catalog catalog = catalogRepository.findById(catalogId)
                .orElseThrow(() -> new CatalogNotFoundException("Catalog not found"));

        if (!catalog.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedAccessException("You don't have access to this catalog");
        }

        catalogRepository.delete(catalog);
    }

    public CatalogResponse updateCatalogAccess(Long catalogId, Long sellerId, boolean hasReadAccess) {
        Catalog catalog = catalogRepository.findById(catalogId)
                .orElseThrow(() -> new CatalogNotFoundException("Catalog not found"));

        if (!catalog.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedAccessException("You don't have access to this catalog");
        }

        catalog.setHasReadAccess(hasReadAccess);
        catalog = catalogRepository.save(catalog);
        
        return mapToResponse(catalog);
    }

    private CatalogResponse mapToResponse(Catalog catalog) {
        CatalogResponse response = new CatalogResponse();
        response.setId(catalog.getId());
        response.setName(catalog.getName());
        response.setDescription(catalog.getDescription());
        response.setFileType(catalog.getFileType());
        response.setPageCount(catalog.getPageCount());
        response.setFileSize(catalog.getFileSize());
        response.setMimeType(catalog.getMimeType());
        response.setHasReadAccess(catalog.getHasReadAccess());
        response.setUploadDate(catalog.getUploadDate());
        response.setUpdatedAt(catalog.getUpdatedAt());
        return response;
    }
}