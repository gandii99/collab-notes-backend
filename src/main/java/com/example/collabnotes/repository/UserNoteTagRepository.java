package com.example.collabnotes.repository;

import com.example.collabnotes.entity.UserNoteTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserNoteTagRepository extends JpaRepository<UserNoteTag, Long> {
    Optional<UserNoteTag> findByNoteIdAndTagId(Long noteId, Long tagId);

    List<UserNoteTag> findAllByNote_IdAndTag_UserId(
            Long noteId,
            Long userId
    );
}
