package com.catalogshare.service;

import com.catalogshare.entity.Seller;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Service
public class GoogleDriveService {

    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String APPLICATION_NAME = "Catalog Sharing App";

    @Autowired
    private GoogleOAuthService googleOAuthService;

    private HttpTransport httpTransport;

    @PostConstruct
    public void init() throws GeneralSecurityException, IOException {
        httpTransport = GoogleNetHttpTransport.newTrustedTransport();
    }

    private Drive getDriveService(Seller seller) throws IOException {
        String accessToken = googleOAuthService.refreshAccessToken(seller.getGoogleRefreshToken());
        
        GoogleCredentials credentials = GoogleCredentials.create(new AccessToken(accessToken, null))
            .createScoped(Collections.singletonList("https://www.googleapis.com/auth/drive.readonly"));

        return new Drive.Builder(httpTransport, JSON_FACTORY, new HttpCredentialsAdapter(credentials))
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    public File getFileMetadata(String fileId, Seller seller) throws IOException {
        Drive service = getDriveService(seller);
        return service.files().get(fileId)
                .setFields("id,name,mimeType,size,createdTime,modifiedTime,parents,webViewLink")
                .execute();
    }

    public InputStream downloadFile(String fileId, Seller seller) throws IOException {
        Drive service = getDriveService(seller);
        return service.files().get(fileId)
                .executeMediaAsInputStream();
    }

    public boolean hasReadAccess(String fileId, Seller seller) {
        try {
            Drive service = getDriveService(seller);
            service.files().get(fileId).setFields("id").execute();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public byte[] getFileContent(String fileId, Seller seller) throws IOException {
        try (InputStream inputStream = downloadFile(fileId, seller)) {
            return inputStream.readAllBytes();
        }
    }

    public boolean validateFileAccess(String fileId, Seller seller) {
        try {
            File file = getFileMetadata(fileId, seller);
            return file != null && file.getId() != null;
        } catch (Exception e) {
            return false;
        }
    }

    public String getFileMimeType(String fileId, Seller seller) throws IOException {
        File file = getFileMetadata(fileId, seller);
        return file.getMimeType();
    }

    public Long getFileSize(String fileId, Seller seller) throws IOException {
        File file = getFileMetadata(fileId, seller);
        return file.getSize();
    }

    public String getFileName(String fileId, Seller seller) throws IOException {
        File file = getFileMetadata(fileId, seller);
        return file.getName();
    }
}