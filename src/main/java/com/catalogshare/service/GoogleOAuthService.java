package com.catalogshare.service;

import com.catalogshare.entity.Seller;
import com.catalogshare.repository.SellerRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.oauth2.Oauth2;
import com.google.api.services.oauth2.model.Userinfo;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class GoogleOAuthService {

    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Arrays.asList(
        "openid",
        "profile", 
        "email",
        "https://www.googleapis.com/auth/drive.readonly"
    );

    @Value("${google.oauth.client-id}")
    private String clientId;

    @Value("${google.oauth.client-secret}")
    private String clientSecret;

    @Value("${google.oauth.redirect-uri}")
    private String redirectUri;

    @Autowired
    private SellerRepository sellerRepository;

    private HttpTransport httpTransport;
    private GoogleAuthorizationCodeFlow flow;

    @PostConstruct
    public void init() throws GeneralSecurityException, IOException {
        httpTransport = GoogleNetHttpTransport.newTrustedTransport();
        
        GoogleClientSecrets.Details web = new GoogleClientSecrets.Details();
        web.setClientId(clientId);
        web.setClientSecret(clientSecret);
        
        GoogleClientSecrets clientSecrets = new GoogleClientSecrets();
        clientSecrets.setWeb(web);

        flow = new GoogleAuthorizationCodeFlow.Builder(
                httpTransport, JSON_FACTORY, clientSecrets, SCOPES)
                .setAccessType("offline")
                .setApprovalPrompt("force")
                .build();
    }

    public String getAuthorizationUrl() {
        return flow.newAuthorizationUrl()
                .setRedirectUri(redirectUri)
                .build();
    }

    public Seller authenticateUser(String authorizationCode) throws IOException {
        GoogleTokenResponse tokenResponse = flow.newTokenRequest(authorizationCode)
                .setRedirectUri(redirectUri)
                .execute();

        String accessToken = tokenResponse.getAccessToken();
        String refreshToken = tokenResponse.getRefreshToken();

        // Get user info
        Oauth2 oauth2 = new Oauth2.Builder(httpTransport, JSON_FACTORY, null)
                .setApplicationName("Catalog Sharing App")
                .build();

        Userinfo userinfo = oauth2.userinfo().get()
                .setOauthToken(accessToken)
                .execute();

        String email = userinfo.getEmail();
        String name = userinfo.getName();
        String googleUserId = userinfo.getId();
        String profilePicture = userinfo.getPicture();

        // Find or create seller
        Optional<Seller> existingSeller = sellerRepository.findByGoogleUserId(googleUserId);
        
        Seller seller;
        if (existingSeller.isPresent()) {
            seller = existingSeller.get();
            seller.setGoogleRefreshToken(refreshToken);
            seller.setEmail(email);
            seller.setBusinessName(name); // Update if changed
            seller.setProfilePictureUrl(profilePicture);
        } else {
            seller = new Seller();
            seller.setEmail(email);
            seller.setBusinessName(name);
            seller.setGoogleUserId(googleUserId);
            seller.setGoogleRefreshToken(refreshToken);
            seller.setProfilePictureUrl(profilePicture);
        }

        return sellerRepository.save(seller);
    }

    public String refreshAccessToken(String refreshToken) throws IOException {
        GoogleTokenResponse tokenResponse = flow.newTokenRequest(refreshToken)
                .setGrantType("refresh_token")
                .execute();
        
        return tokenResponse.getAccessToken();
    }
}