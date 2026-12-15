package com.example.collabnotes.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class UserNoteTagId implements Serializable {

    private Long noteId;
    private Long tagId;
}