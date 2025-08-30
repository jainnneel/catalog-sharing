package com.catalogshare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CatalogRequest {
    
    @NotBlank(message = "Drive file ID is required")
    private String driveFileId;
    
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    private String name;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    public CatalogRequest() {}
    
    public String getDriveFileId() {
        return driveFileId;
    }
    
    public void setDriveFileId(String driveFileId) {
        this.driveFileId = driveFileId;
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
}