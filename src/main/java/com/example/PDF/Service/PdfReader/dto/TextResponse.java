package com.example.PDF.Service.PdfReader.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TextResponse {
    private int pageCount;
    private String text;
}

