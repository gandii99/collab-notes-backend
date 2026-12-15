package com.example.collabnotes.mapper;

import com.example.collabnotes.dto.NoteResponse;
import com.example.collabnotes.dto.UserTagResponse;
import com.example.collabnotes.entity.Note;
import com.example.collabnotes.enums.Permission;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NoteResponseMapper {

    public NoteResponse map(Note note, Permission permission, boolean owner, List<NoteResponse.SharedToUsers> sharedToUsers, boolean favorite, List<UserTagResponse> tags) {

        if (note == null) {
            return null;
        }

        return NoteResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .content(note.getContent())
                .createdBy(note.getCreatedBy()
                        .getId())
                .createdAt(note.getCreatedAt()
                        .toInstant()
                        .toString())
                .permission(permission)
                .owner(owner)
                .sharedToUsers(
                        sharedToUsers != null ? sharedToUsers : List.of()
                )
                .favorite(favorite)
                .tags(tags != null ? tags : List.of())
                .build();
    }

//    public NoteResponse map(Note note) {
//        return map(note, Permission.WRITE, false, List.of(), false, List.of());
//    }
}
