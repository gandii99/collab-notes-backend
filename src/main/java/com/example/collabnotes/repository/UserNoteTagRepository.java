package com.example.collabnotes.repository;

import com.example.collabnotes.entity.UserNoteTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserNoteTagRepository extends JpaRepository<UserNoteTag, Long> {
    Optional<UserNoteTag> findByIdAndTagUserId(Long id, Long userId);
}
