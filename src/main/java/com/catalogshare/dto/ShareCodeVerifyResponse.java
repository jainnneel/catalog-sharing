package com.catalogshare.dto;

public class ShareCodeVerifyResponse {
    
    private String sessionToken;
    private String catalogName;
    private Integer pageCount;
    private String sellerBusinessName;
    
    public ShareCodeVerifyResponse() {}
    
    public String getSessionToken() {
        return sessionToken;
    }
    
    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }
    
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
}