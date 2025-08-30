package com.catalogshare.service;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class WatermarkService {

    private static final String CONFIDENTIAL_TEXT = "CONFIDENTIAL";
    private static final Color WATERMARK_COLOR = new Color(128, 128, 128, 80); // Semi-transparent gray
    private static final Color BORDER_COLOR = new Color(200, 200, 200, 120);
    private static final Font WATERMARK_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font DETAILS_FONT = new Font("Arial", Font.PLAIN, 16);

    public byte[] addWatermark(byte[] imageBytes, String buyerPhone, String sellerBusinessName) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
        
        // Create a copy of the original image
        BufferedImage watermarkedImage = new BufferedImage(
            originalImage.getWidth(), 
            originalImage.getHeight(), 
            BufferedImage.TYPE_INT_RGB
        );
        
        Graphics2D g2d = watermarkedImage.createGraphics();
        
        // Enable anti-aliasing for better text quality
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw the original image
        g2d.drawImage(originalImage, 0, 0, null);
        
        // Add border pattern
        addBorderPattern(g2d, originalImage.getWidth(), originalImage.getHeight());
        
        // Add diagonal watermark
        addDiagonalWatermark(g2d, originalImage.getWidth(), originalImage.getHeight(), 
                            buyerPhone, sellerBusinessName);
        
        // Add corner watermarks
        addCornerWatermarks(g2d, originalImage.getWidth(), originalImage.getHeight(),
                          buyerPhone, sellerBusinessName);
        
        g2d.dispose();
        
        // Convert to byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(watermarkedImage, "PNG", baos);
        return baos.toByteArray();
    }

    private void addBorderPattern(Graphics2D g2d, int width, int height) {
        g2d.setColor(BORDER_COLOR);
        g2d.setStroke(new BasicStroke(2.0f));
        
        // Draw border
        g2d.drawRect(10, 10, width - 20, height - 20);
        
        // Add corner decorations
        int cornerSize = 30;
        g2d.drawLine(10, 10, 10 + cornerSize, 10);
        g2d.drawLine(10, 10, 10, 10 + cornerSize);
        
        g2d.drawLine(width - 10, 10, width - 10 - cornerSize, 10);
        g2d.drawLine(width - 10, 10, width - 10, 10 + cornerSize);
        
        g2d.drawLine(10, height - 10, 10 + cornerSize, height - 10);
        g2d.drawLine(10, height - 10, 10, height - 10 - cornerSize);
        
        g2d.drawLine(width - 10, height - 10, width - 10 - cornerSize, height - 10);
        g2d.drawLine(width - 10, height - 10, width - 10, height - 10 - cornerSize);
    }

    private void addDiagonalWatermark(Graphics2D g2d, int width, int height, 
                                    String buyerPhone, String sellerBusinessName) {
        
        g2d.setColor(WATERMARK_COLOR);
        g2d.setFont(WATERMARK_FONT);
        
        // Calculate diagonal rotation
        double angle = Math.atan2(height, width);
        double diagonal = Math.sqrt(width * width + height * height);
        
        // Save the original transform
        AffineTransform originalTransform = g2d.getTransform();
        
        // Move to center and rotate
        g2d.translate(width / 2.0, height / 2.0);
        g2d.rotate(angle);
        
        // Add multiple watermark lines along the diagonal
        String[] watermarkLines = {
            CONFIDENTIAL_TEXT,
            buyerPhone != null ? "Ph: " + buyerPhone : "",
            sellerBusinessName,
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        };
        
        FontMetrics fm = g2d.getFontMetrics();
        int lineHeight = fm.getHeight();
        int totalHeight = lineHeight * watermarkLines.length;
        
        for (int i = 0; i < watermarkLines.length; i++) {
            if (watermarkLines[i].isEmpty()) continue;
            
            int textWidth = fm.stringWidth(watermarkLines[i]);
            int x = -textWidth / 2;
            int y = -totalHeight / 2 + (i * lineHeight) + fm.getAscent();
            
            g2d.drawString(watermarkLines[i], x, y);
        }
        
        // Restore the original transform
        g2d.setTransform(originalTransform);
    }

    private void addCornerWatermarks(Graphics2D g2d, int width, int height,
                                   String buyerPhone, String sellerBusinessName) {
        
        g2d.setColor(WATERMARK_COLOR);
        g2d.setFont(DETAILS_FONT);
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        
        // Top-left corner
        g2d.drawString(CONFIDENTIAL_TEXT, 20, 35);
        
        // Top-right corner
        if (sellerBusinessName != null && !sellerBusinessName.isEmpty()) {
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(sellerBusinessName);
            g2d.drawString(sellerBusinessName, width - textWidth - 20, 35);
        }
        
        // Bottom-left corner
        if (buyerPhone != null && !buyerPhone.isEmpty()) {
            g2d.drawString("Ph: " + buyerPhone, 20, height - 20);
        }
        
        // Bottom-right corner
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(timestamp);
        g2d.drawString(timestamp, width - textWidth - 20, height - 20);
    }
}