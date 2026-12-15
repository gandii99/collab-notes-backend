package com.example.collabnotes.dto;

import lombok.Data;

@Data
public class CreateUserNoteTagRequest {
    private Long UserTagId;
    private Long UserNoteId;
}
