package com.catalogshare.dto;

import com.catalogshare.entity.Catalog;
import java.time.LocalDateTime;

public class CatalogResponse {
    
    private Long id;
    private String name;
    private String description;
    private Catalog.FileType fileType;
    private Integer pageCount;
    private Long fileSize;
    private String mimeType;
    private Boolean hasReadAccess;
    private LocalDateTime uploadDate;
    private LocalDateTime updatedAt;
    
    public CatalogResponse() {}
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Catalog.FileType getFileType() {
        return fileType;
    }
    
    public void setFileType(Catalog.FileType fileType) {
        this.fileType = fileType;
    }
    
    public Integer getPageCount() {
        return pageCount;
    }
    
    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    
    public Boolean getHasReadAccess() {
        return hasReadAccess;
    }
    
    public void setHasReadAccess(Boolean hasReadAccess) {
        this.hasReadAccess = hasReadAccess;
    }
    
    public LocalDateTime getUploadDate() {
        return uploadDate;
    }
    
    public void setUploadDate(LocalDateTime uploadDate) {
        this.uploadDate = uploadDate;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}