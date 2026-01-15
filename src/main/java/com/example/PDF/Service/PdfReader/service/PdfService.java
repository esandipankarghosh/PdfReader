package com.example.PDF.Service.PdfReader.service;


import com.example.PDF.Service.PdfReader.dto.FormFieldDto;
import com.example.PDF.Service.PdfReader.dto.MetadataResponse;
import com.example.PDF.Service.PdfReader.dto.TextResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class PdfService {

    public TextResponse extractText(MultipartFile file) throws IOException {
        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(doc);
            return new TextResponse(doc.getNumberOfPages(), text);
        }
    }

    public MetadataResponse readMetadata(MultipartFile file) throws IOException {
        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            PDDocumentInformation info = doc.getDocumentInformation();
            return MetadataResponse.builder()
                    .title(info.getTitle())
                    .author(info.getAuthor())
                    .subject(info.getSubject())
                    .keywords(info.getKeywords())
                    .producer(info.getProducer())
                    .creationDate(info.getCreationDate() != null ? info.getCreationDate().toInstant() : null)
                    .modifiedDate(info.getModificationDate() != null ? info.getModificationDate().toInstant() : null)
                    .pageCount(doc.getNumberOfPages())
                    .build();
        }
    }

    public byte[] renderPageAsPng(MultipartFile file, int page, int dpi) throws IOException {
        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            if (page < 1 || page > doc.getNumberOfPages()) {
                throw new IllegalArgumentException("Page out of range [1.." + doc.getNumberOfPages() + "]");
            }
            PDFRenderer renderer = new PDFRenderer(doc);
            BufferedImage img = renderer.renderImageWithDPI(page - 1, dpi);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            return baos.toByteArray();
        }
    }

    public List<FormFieldDto> listFormFields(MultipartFile file) throws IOException {
        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            PDAcroForm form = doc.getDocumentCatalog().getAcroForm();
            List<FormFieldDto> fields = new ArrayList<>();
            if (form != null) {
                for (PDField field : form.getFields()) {
                    fields.add(new FormFieldDto(
                            field.getFullyQualifiedName(),
                            field.getClass().getSimpleName(),
                            field.getValueAsString()
                    ));
                }
            }
            return fields;
        }
    }


    public List<String> extractEmbeddedImagesBase64(MultipartFile file) throws IOException {
        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            List<String> images = new ArrayList<>();

            for (PDPage page : doc.getPages()) {
                PDResources resources = page.getResources();
                if (resources == null) continue;

                // Iterate all XObjects; some will be images (PDImageXObject), others may be Forms, etc.
                for (var name : resources.getXObjectNames()) {
                    PDXObject xObject = resources.getXObject(name);
                    if (xObject instanceof PDImageXObject pdImage) {
                        BufferedImage bi = pdImage.getImage(); // <-- getImage() is on PDImageXObject
                        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                            ImageIO.write(bi, "png", baos);
                            images.add(Base64.getEncoder().encodeToString(baos.toByteArray()));
                        }
                    }
                }
            }

            return images;
        }
    }

}

