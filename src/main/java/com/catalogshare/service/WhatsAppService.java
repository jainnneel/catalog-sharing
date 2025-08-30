package com.catalogshare.service;

import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class WhatsAppService {

    private static final String WHATSAPP_BASE_URL = "https://wa.me/?text=";

    public String generateShareLink(String shareCode, String catalogName, String businessName) {
        String message = String.format(
            "🛍️ *%s* has shared their product catalog with you!\n\n" +
            "📋 *Catalog:* %s\n" +
            "🔐 *Access Code:* %s\n\n" +
            "Click here to view: [View Catalog Link]\n\n" +
            "⚠️ This is a secure link. Please don't share the code with others.",
            businessName, catalogName, shareCode
        );
        
        try {
            String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8.toString());
            return WHATSAPP_BASE_URL + encodedMessage;
        } catch (UnsupportedEncodingException e) {
            return WHATSAPP_BASE_URL + "Catalog%20Code%3A%20" + shareCode;
        }
    }

    public String generateOrderInquiryLink(String businessName, String catalogName, String buyerPhone) {
        String message = String.format(
            "Hi %s! 👋\n\n" +
            "I'm interested in the products from your catalog: *%s*\n\n" +
            "Could you please share more details about pricing and availability?\n\n" +
            "Thank you!",
            businessName, catalogName
        );
        
        try {
            String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8.toString());
            return WHATSAPP_BASE_URL + encodedMessage;
        } catch (UnsupportedEncodingException e) {
            return WHATSAPP_BASE_URL + "Inquiry%20about%20" + catalogName;
        }
    }

    public String generateDirectChatLink(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return null;
        }
        
        // Remove non-digit characters
        String cleanPhone = phoneNumber.replaceAll("[^0-9]", "");
        
        // Add country code if not present (assuming India +91)
        if (!cleanPhone.startsWith("91") && cleanPhone.length() == 10) {
            cleanPhone = "91" + cleanPhone;
        }
        
        return "https://wa.me/" + cleanPhone;
    }
}