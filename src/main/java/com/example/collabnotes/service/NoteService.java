package com.example.collabnotes.service;

import com.example.collabnotes.dto.CreateNoteRequest;
import com.example.collabnotes.dto.NoteResponse;
import com.example.collabnotes.dto.UpdateNoteRequest;
import com.example.collabnotes.entity.Note;
import com.example.collabnotes.entity.NoteShare;
import com.example.collabnotes.entity.User;
import com.example.collabnotes.enums.Permission;
import com.example.collabnotes.mapper.CreateNoteRequestMapper;
import com.example.collabnotes.mapper.NoteResponseMapper;
import com.example.collabnotes.repository.NoteRepository;
import com.example.collabnotes.repository.NoteShareRepository;
import com.example.collabnotes.repository.UserRepository;
import com.example.collabnotes.security.CurrentUserProvider;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final NoteResponseMapper noteResponseMapper;
    private final CreateNoteRequestMapper createNoteRequestMapper;
    private final CurrentUserProvider currentUserProvider;
    private final NoteShareService noteShareService;
    private final NoteShareRepository noteShareRepository;


    private boolean verifyUserIsNoteOwner(Long noteId, Long userId) {
        return (noteRepository.findByIdAndCreatedBy_Id(noteId, userId)).isPresent();
    }

    public List<NoteResponse> getAllNotes() {

        Long userId = currentUserProvider.requireUserId();

        List<NoteResponse> ownNotes = noteRepository.findAllByCreatedBy_Id(userId)
                .stream()
                .map(note -> noteResponseMapper.map(note, Permission.WRITE, true, List.of()))
                .toList();

        List<NoteResponse> sharedNotes = noteShareService.getSharedNotesForUser()
                .stream()
                .map(sharedNote -> noteResponseMapper.map(
                        sharedNote.getNote(),
                        sharedNote.getPermission(),
                        false, List.of()))
                .toList();


        return Stream.concat(ownNotes.stream(), sharedNotes.stream())
                .toList();
    }

    public NoteResponse getNoteById(Long noteId) {
        Long userId = currentUserProvider.requireUserId();
        System.out.println("=======================================");
        System.out.println("=======================================");
        System.out.println("=======================================");
        System.out.println("=======================================");
        System.out.println("=======================================");

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new EntityNotFoundException("Note with id: " + noteId + " not found"));

        List<NoteShare> noteShares = noteShareRepository.findAllByNoteId(noteId);
        
        List<NoteResponse.SharedToUsers> sharedToUsers = noteShares.stream()
                .map(noteShare -> new NoteResponse.SharedToUsers(
                        noteShare.getUser()
                                .getId(),
                        noteShare.getUser()
                                .getEmail(),
                        noteShare.getPermission()
                ))
                .toList();


        if (note.getCreatedBy()
                .getId()
                .equals(userId)) {
            return noteResponseMapper.map(note, Permission.WRITE, true, sharedToUsers);
        } else {
            Optional<NoteShare> resultNote = note.getNoteShares()
                    .stream()
                    .filter(noteShare -> noteShare.getUser()
                            .getId()
                            .equals(userId))
                    .findFirst();

            if (resultNote.isEmpty()) {
                throw new AccessDeniedException("User with id: " + userId + " does not have access to note with id: " + noteId);
            } else {
                return noteResponseMapper.map(note, resultNote.orElseThrow()
                        .getPermission(), false, sharedToUsers
                );
            }


        }
    }

    public NoteResponse createNote(CreateNoteRequest createNoteRequest) {
        Long userId = currentUserProvider.requireUserId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Note noteToCreate = createNoteRequestMapper.map(createNoteRequest);
        noteToCreate.setCreatedBy(user);
        Note noteCreated = noteRepository.save(noteToCreate);
        return noteResponseMapper.map(noteCreated, Permission.WRITE, true, List.of());
    }

    @Transactional
    public NoteResponse updateNoteFromWs(Long noteId, Long userId, String title, String content) {
        System.out.println("Received title: " + title);
        System.out.println("Received content: " + content);

        if ((title == null || title.isBlank()) && (content == null || content.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PATCH body must contain at least one field: title or content");
        }

        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }

//        Note note = noteRepository.findByIdAndCreatedBy_Id(noteId, userId)
//                .orElseThrow(() -> new EntityNotFoundException("Note with id: " + noteId + " not found"));

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new EntityNotFoundException("Note with id: " + noteId + " not found"));


        boolean currentUserIsOwner = note.getCreatedBy()
                .getId()
                .equals(userId);

        boolean userCanModify = currentUserIsOwner || note.getNoteShares()
                .stream()
                .anyMatch(noteShare -> noteShare.getUser()
                        .getId()
                        .equals(userId) && noteShare.getPermission() == Permission.WRITE);
        if (!userCanModify) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is not allowed to modify this note");
        }

        if (title != null && !title.isBlank()) {
            note.setTitle(title);
        }
        if (content != null && !content.isBlank()) {
            note.setContent(content);
        }

        Note savedNote = noteRepository.save(note);

        return noteResponseMapper.map(savedNote, Permission.WRITE, true, List.of());
    }

    @Transactional
    public NoteResponse updateNote(Long noteId, UpdateNoteRequest updateNoteRequest) {

        if (updateNoteRequest == null || (updateNoteRequest.getTitle() == null && updateNoteRequest.getContent() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PATCH body must contain at least one field: title or content");
        }

        Long userId = currentUserProvider.requireUserId();

        Note note = noteRepository.findByIdAndCreatedBy_Id(noteId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Note with id: " + noteId + " not found"));

        System.out.println("Received title: " + updateNoteRequest.getTitle());
        System.out.println("Received content: " + updateNoteRequest.getContent());
        if (updateNoteRequest.getTitle() != null) {
            note.setTitle(updateNoteRequest.getTitle());
        }
        if (updateNoteRequest.getContent() != null) {
            note.setContent(updateNoteRequest.getContent());
        }

        Note savedNote = noteRepository.save(note);

        return noteResponseMapper.map(savedNote, Permission.WRITE, true, List.of());
    }

    @Transactional
    public void deleteNoteById(Long noteId) {
        Long userId = currentUserProvider.requireUserId();


        long deletedNotes = noteRepository.deleteByIdAndCreatedBy_Id(noteId, userId);

        if (deletedNotes == 0) {
            throw new EntityNotFoundException("Note with id: " + noteId + " not found");
        }
    }

    public boolean isNoteOwner(Long noteId, Long userId) {
        return noteRepository.findByIdAndCreatedBy_Id(noteId, userId)
                .isPresent();
    }
}
