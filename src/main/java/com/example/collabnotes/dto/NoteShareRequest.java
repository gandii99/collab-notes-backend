package com.example.collabnotes.dto;

import com.example.collabnotes.enums.Permission;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NoteShareRequest {
    @NotNull
    private Permission permission;
    @Email
    @NotBlank
    private String email;
}
