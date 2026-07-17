package com.example.collabnotes.service;

import com.example.collabnotes.dto.NoteResponse;
import com.example.collabnotes.dto.NoteShareRequest;
import com.example.collabnotes.entity.Note;
import com.example.collabnotes.entity.NoteShare;
import com.example.collabnotes.entity.User;
import com.example.collabnotes.enums.Permission;
import com.example.collabnotes.mapper.NoteResponseMapper;
import com.example.collabnotes.repository.NoteRepository;
import com.example.collabnotes.repository.NoteShareRepository;
import com.example.collabnotes.repository.UserRepository;
import com.example.collabnotes.security.CurrentUserProvider;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NoteShareService {

    private final CurrentUserProvider currentUserProvider;
    private final NoteShareRepository noteShareRepository;
    private final NoteRepository noteRepository;
    private final NoteResponseMapper noteResponseMapper;
    private final UserRepository userRepository;

    public List<NoteShare> getSharedNotesForUser() {

        Long userId = currentUserProvider.requireUserId();

        return noteShareRepository.findAllByUser_Id(userId);
    }


    public void shareNote(Long noteId, NoteShareRequest noteShareRequest) {
        Permission permission = noteShareRequest.getPermission();
        String email = noteShareRequest.getEmail();

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new EntityNotFoundException("Note not found with id: " + noteId));
        if (
                !(note.getCreatedBy()
                        .getId()
                        .equals(currentUserProvider.requireUserId()))
        ) {
            throw new AccessDeniedException("Access denied");
        }

        Optional<User> user = Optional.of(userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found with email: " + email)));


        NoteShare noteShare = new NoteShare();
        noteShare.setNote(note);
        noteShare.setUser(user.get());
        noteShare.setPermission(permission);
        noteShareRepository.save(noteShare);
    }

}
