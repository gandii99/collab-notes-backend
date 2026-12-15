package com.example.collabnotes.service;

import com.example.collabnotes.dto.CreateNoteRequest;
import com.example.collabnotes.dto.NoteResponse;
import com.example.collabnotes.dto.UpdateNoteRequest;
import com.example.collabnotes.dto.UserTagResponse;
import com.example.collabnotes.entity.*;
import com.example.collabnotes.enums.Permission;
import com.example.collabnotes.mapper.CreateNoteRequestMapper;
import com.example.collabnotes.mapper.NoteResponseMapper;
import com.example.collabnotes.mapper.UserTagResponseMapper;
import com.example.collabnotes.repository.*;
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
    private final UserNoteTagRepository userNoteTagRepository;
    private final UserTagRepository userTagRepository;
    private final UserFavoriteNoteRepository userFavoriteNoteRepository;
    private final UserTagResponseMapper userTagResponseMapper;


    private boolean verifyUserIsNoteOwner(Long noteId, Long userId) {
        return (noteRepository.findByIdAndCreatedBy_Id(noteId, userId)).isPresent();
    }

    private NoteResponse mapNoteForUser(
            Note note,
            Permission permission,
            boolean owner,
            List<NoteResponse.SharedToUsers> sharedToUsers,
            Long userId
    ) {
        boolean favorite = userFavoriteNoteRepository
                .findByNoteIdAndUserId(note.getId(), userId)
                .isPresent();

        List<UserTagResponse> tags = userNoteTagRepository
                .findAllByNote_IdAndTag_UserId(note.getId(), userId)
                .stream()
                .map(UserNoteTag::getTag)
                .map(userTagResponseMapper::map)
                .toList();

        return noteResponseMapper.map(
                note,
                permission,
                owner,
                sharedToUsers,
                favorite,
                tags
        );
    }

    public List<NoteResponse> getAllNotes() {

        Long userId = currentUserProvider.requireUserId();

        List<NoteResponse> ownNotes = noteRepository.findAllByCreatedBy_Id(userId)
                .stream()
                .map(note -> mapNoteForUser(note, Permission.WRITE, true, List.of(), userId))
                .toList();


        List<NoteResponse> sharedNotes = noteShareService.getSharedNotesForUser()
                .stream()
                .map(sharedNote -> mapNoteForUser(
                        sharedNote.getNote(),
                        sharedNote.getPermission(),
                        false,
                        List.of(),
                        userId))
                .toList();


        return Stream.concat(ownNotes.stream(), sharedNotes.stream())
                .toList();
    }

    public NoteResponse getNoteById(Long noteId) {
        Long userId = currentUserProvider.requireUserId();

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
            return mapNoteForUser(note, Permission.WRITE, true, sharedToUsers, userId);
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
                return mapNoteForUser(note, resultNote.orElseThrow()
                        .getPermission(), false, sharedToUsers, userId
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
        return noteResponseMapper.map(noteCreated, Permission.WRITE, true, List.of(), false, List.of());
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

        return noteResponseMapper.map(savedNote, Permission.WRITE, true, List.of(), false, List.of());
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

        return noteResponseMapper.map(savedNote, Permission.WRITE, true, List.of(), false, List.of());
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


    @Transactional
    public void toggleUserNoteTag(Long noteId, Long tagId) {
        Long userId = currentUserProvider.requireUserId();

        Note note = noteRepository.findById(
                        noteId
                )
                .orElseThrow(() -> new EntityNotFoundException("Note not found"));

        UserTag tag = userTagRepository.findByIdAndUserId(
                        tagId, userId
                )
                .orElseThrow(() -> new EntityNotFoundException("Tag not found"));

        userNoteTagRepository.findByNoteIdAndTagId(noteId, tagId)
                .ifPresentOrElse(
                        userNoteTagRepository::delete,
                        () -> {
                            UserNoteTag userNoteTag = UserNoteTag.builder()
                                    .id(new UserNoteTagId(noteId, tagId))
                                    .note(note)
                                    .tag(tag)
                                    .build();
                            userNoteTagRepository.save(userNoteTag);
                        }
                );

    }


    @Transactional
    public void toggleFavoriteNote(Long noteId) {
        Long userId = currentUserProvider.requireUserId();

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new EntityNotFoundException("Note not found"));


        userFavoriteNoteRepository.findByNoteIdAndUserId(
                        noteId, userId
                )
                .ifPresentOrElse(
                        userFavoriteNoteRepository::delete,
                        () -> {
                            User user = userRepository.getReferenceById(userId);
                            UserFavoriteNote userFavoriteNote = UserFavoriteNote.builder()
                                    .id(new UserFavoriteNoteId(userId, noteId))
                                    .note(note)
                                    .user(user)
                                    .build();
                            userFavoriteNoteRepository.save(userFavoriteNote);
                        }
                );

    }
}
