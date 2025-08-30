package com.catalogshare.dto;

import com.catalogshare.entity.Seller;

public class AuthResponse {
    private String token;
    private Seller seller;
    
    public AuthResponse() {}
    
    public AuthResponse(String token, Seller seller) {
        this.token = token;
        this.seller = seller;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public Seller getSeller() {
        return seller;
    }
    
    public void setSeller(Seller seller) {
        this.seller = seller;
    }
}