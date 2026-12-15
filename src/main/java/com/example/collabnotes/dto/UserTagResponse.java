package com.example.collabnotes.dto;

import com.example.collabnotes.enums.Permission;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserTagResponse {

    private Long id;
    private String name;
    private String textColor;
    private String backgroundColor;

}
