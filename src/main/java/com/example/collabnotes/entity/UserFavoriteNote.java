package com.example.collabnotes.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_favorite_notes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFavoriteNote {

    @EmbeddedId
    private UserFavoriteNoteId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("noteId")
    @JoinColumn(name = "note_id")
    private Note note;
}