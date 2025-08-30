package com.catalogshare.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.List;

@Service
public class PDFProcessingService {

    private static final float PDF_DPI = 150f; // DPI for PDF to image conversion

    public List<byte[]> convertPDFToImages(byte[] pdfBytes) throws IOException {
        List<byte[]> images = new ArrayList<>();
        
        try (PDDocument document = PDDocument.load(pdfBytes)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            
            for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(pageIndex, PDF_DPI);
                
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(bufferedImage, "PNG", baos);
                images.add(baos.toByteArray());
            }
        }
        
        return images;
    }

    public int getPageCount(byte[] pdfBytes) throws IOException {
        try (PDDocument document = PDDocument.load(pdfBytes)) {
            return document.getNumberOfPages();
        }
    }

    public byte[] getPageAsImage(byte[] pdfBytes, int pageNumber) throws IOException {
        try (PDDocument document = PDDocument.load(pdfBytes)) {
            if (pageNumber < 0 || pageNumber >= document.getNumberOfPages()) {
                throw new IllegalArgumentException("Invalid page number: " + pageNumber);
            }
            
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(pageNumber, PDF_DPI);
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(bufferedImage, "PNG", baos);
            return baos.toByteArray();
        }
    }

    public boolean isPDF(String mimeType) {
        return "application/pdf".equalsIgnoreCase(mimeType);
    }

    public boolean isImage(String mimeType) {
        return mimeType != null && mimeType.toLowerCase().startsWith("image/");
    }
}