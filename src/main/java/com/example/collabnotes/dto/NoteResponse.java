package com.example.collabnotes.dto;

import com.example.collabnotes.enums.Permission;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class NoteResponse {
    private Long id;
    private String title;
    private String content;
    private Long createdBy;
    private String createdAt;
    private Permission permission;
    private boolean owner;

    private List<SharedToUsers> sharedToUsers;

    public record SharedToUsers(
            Long userId,
            String email,
            Permission permission
    ) {
    }
}
