package com.example.collabnotes.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_note_tags",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"note_id", "tag_id"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserNoteTag {

    @EmbeddedId
    private UserNoteTagId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("noteId")
    @JoinColumn(name = "note_id")
    private Note note;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("tagId")
    @JoinColumn(name = "tag_id")
    private UserTag tag;
}
