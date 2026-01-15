package com.example.PDF.Service.PdfReader.controller;


import com.example.PDF.Service.PdfReader.dto.FormFieldDto;
import com.example.PDF.Service.PdfReader.dto.MetadataResponse;
import com.example.PDF.Service.PdfReader.dto.TextResponse;
import com.example.PDF.Service.PdfReader.service.PdfService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/pdf")
@Validated
public class PdfController {

    private final PdfService pdfService;

    public PdfController(PdfService pdfService) {
        this.pdfService = pdfService;
    }

    /** Extract full text */
    @PostMapping(value = "/text", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TextResponse> extractText(@RequestPart("file") @NotNull MultipartFile file) throws Exception {
        if(file.isEmpty()){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(pdfService.extractText(file)) ;
    }

    /** Read metadata */
    @PostMapping(value = "/metadata", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MetadataResponse> metadata(@RequestPart("file") @NotNull MultipartFile file) throws Exception {
        return ResponseEntity.ok(pdfService.readMetadata(file));
    }

    /** Render a specific page as PNG */
    @PostMapping(value = "/render", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> render(
            @RequestPart("file") @NotNull MultipartFile file,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "150") @Min(50) int dpi) throws Exception {

        byte[] png = pdfService.renderPageAsPng(file, page, dpi);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=page-" + page + ".png")
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    /** List form fields (AcroForm) */
    @PostMapping(value = "/forms", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<FormFieldDto>> forms(@RequestPart("file") @NotNull MultipartFile file) throws Exception {
        return ResponseEntity.ok(pdfService.listFormFields(file));
    }

    /** Extract embedded images (as Base64 PNG) */
    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<String>>  images(@RequestPart("file") @NotNull MultipartFile file) throws Exception {
        return ResponseEntity.ok(pdfService.extractEmbeddedImagesBase64(file));
    }
}

