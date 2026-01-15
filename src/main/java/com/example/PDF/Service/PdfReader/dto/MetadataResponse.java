package com.example.PDF.Service.PdfReader.dto;


import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class MetadataResponse {
    private String title;
    private String author;
    private String subject;
    private String keywords;
    private String producer;
    private Instant creationDate;
    private Instant modifiedDate;
    private int pageCount;
}

