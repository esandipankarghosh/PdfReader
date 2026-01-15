package com.example.PDF.Service.PdfReader.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FormFieldDto {
    private String name;
    private String type;
    private String value;
}

