package com.example.collabnotes.dto;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class CreateUserTagRequest {
    private String name;
    private String textColor;
    private String backgroundColor;
}
