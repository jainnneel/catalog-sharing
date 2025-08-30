package com.catalogshare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ShareCodeVerifyRequest {
    
    @NotBlank(message = "Share code is required")
    @Size(min = 6, max = 6, message = "Share code must be exactly 6 characters")
    private String code;
    
    @Size(max = 100, message = "Device ID cannot exceed 100 characters")
    private String deviceId;
    
    @Size(max = 15, message = "Phone number cannot exceed 15 characters")
    private String buyerPhone;
    
    public ShareCodeVerifyRequest() {}
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getBuyerPhone() {
        return buyerPhone;
    }
    
    public void setBuyerPhone(String buyerPhone) {
        this.buyerPhone = buyerPhone;
    }
}