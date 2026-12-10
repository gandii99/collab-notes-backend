package com.example.collabnotes.repository;


import com.example.collabnotes.entity.NoteShare;
import com.example.collabnotes.enums.Permission;
import org.aspectj.weaver.ast.Not;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteShareRepository extends JpaRepository<NoteShare, Long> {

    boolean existsByNote_IdAndUser_Id(Long noteId, Long userId);

    boolean existsByNote_IdAndUser_IdAndPermission(Long noteId, Long userId, Permission permission);

    List<NoteShare> findAllByUser_Id(Long userId);

    List<NoteShare> findAllByNoteId(Long noteId);

    Optional<NoteShare> findByNote_IdAndUser_Id(Long noteId, Long userId);

    @Query("SELECT ns FROM NoteShare ns WHERE ns.note.id = :noteId AND ns.user.id = :userId AND ns.deletedAt IS NULL")
    Optional<NoteShare> findActiveByNoteIdAndUserId(@Param("noteId") Long noteId, @Param("userId") Long userId);
}

