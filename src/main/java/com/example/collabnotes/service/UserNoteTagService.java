package com.example.collabnotes.service;

import com.example.collabnotes.dto.CreateUserNoteTagRequest;
import com.example.collabnotes.entity.Note;
import com.example.collabnotes.entity.User;
import com.example.collabnotes.entity.UserNoteTag;
import com.example.collabnotes.entity.UserTag;
import com.example.collabnotes.repository.NoteRepository;
import com.example.collabnotes.repository.UserNoteTagRepository;
import com.example.collabnotes.repository.UserRepository;
import com.example.collabnotes.repository.UserTagRepository;
import com.example.collabnotes.security.CurrentUserProvider;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserNoteTagService {

    private final CurrentUserProvider currentUserProvider;
    private final UserNoteTagRepository userNoteTagRepository;
    private final UserTagRepository userTagRepository;
    private final NoteRepository noteRepository;

    @Transactional
    public void createUserNoteTag(CreateUserNoteTagRequest request) {
        Long userId = currentUserProvider.requireUserId();

        Note note = noteRepository.findByIdAndUserId(
                        request.getUserNoteId(), userId
                )
                .orElseThrow(() -> new EntityNotFoundException("Note not found"));

        UserTag tag = userTagRepository.findByIdAndUserId(
                        request.getUserTagId(), userId
                )
                .orElseThrow(() -> new EntityNotFoundException("Tag not found"));

        UserNoteTag userNoteTag = UserNoteTag.builder()
                .note(note)
                .tag(tag)
                .build();

        userNoteTagRepository.save(userNoteTag);
    }

    @Transactional
    public void deleteUserNoteTag(Long userNoteTagId) {
        Long userId = currentUserProvider.requireUserId();

        UserNoteTag userNoteTag = userNoteTagRepository
                .findByIdAndTagUserId(userNoteTagId, userId)
                .orElseThrow(() -> new EntityNotFoundException("User note tag not found"));

        userNoteTagRepository.delete(userNoteTag);
    }
}
