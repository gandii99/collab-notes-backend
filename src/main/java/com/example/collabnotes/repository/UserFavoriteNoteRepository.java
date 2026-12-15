package com.example.collabnotes.repository;


import com.example.collabnotes.entity.UserFavoriteNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserFavoriteNoteRepository extends JpaRepository<UserFavoriteNote, Long> {
    Optional<UserFavoriteNote> findByNoteIdAndUserId(Long noteId, Long userId);
}
