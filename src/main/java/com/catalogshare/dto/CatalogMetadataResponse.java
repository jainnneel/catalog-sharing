package com.catalogshare.dto;

import com.catalogshare.entity.Catalog;

public class CatalogMetadataResponse {
    
    private String catalogName;
    private Integer pageCount;
    private String sellerBusinessName;
    private Catalog.FileType fileType;
    
    public CatalogMetadataResponse() {}
    
    public String getCatalogName() {
        return catalogName;
    }
    
    public void setCatalogName(String catalogName) {
        this.catalogName = catalogName;
    }
    
    public Integer getPageCount() {
        return pageCount;
    }
    
    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }
    
    public String getSellerBusinessName() {
        return sellerBusinessName;
    }
    
    public void setSellerBusinessName(String sellerBusinessName) {
        this.sellerBusinessName = sellerBusinessName;
    }
    
    public Catalog.FileType getFileType() {
        return fileType;
    }
    
    public void setFileType(Catalog.FileType fileType) {
        this.fileType = fileType;
    }
}