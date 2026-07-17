package com.example.collabnotes.controller;

import com.example.collabnotes.dto.NoteResponse;
import com.example.collabnotes.entity.Note;
import com.example.collabnotes.enums.Permission;
import com.example.collabnotes.repository.NoteShareRepository;
import com.example.collabnotes.service.NoteService;
import com.example.collabnotes.service.UserService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class NotesWsController {

    private final SimpMessagingTemplate messagingTemplate;
    private final NoteService noteService;
    private final NoteShareRepository noteShareRepository;


    public NotesWsController(SimpMessagingTemplate messagingTemplate, NoteService noteService, NoteShareRepository noteShareRepository) {
        this.messagingTemplate = messagingTemplate;
        this.noteService = noteService;
        this.noteShareRepository = noteShareRepository;
    }

    @MessageMapping("/note/{noteId}/edit")
    @SendTo("/topic/note/{noteId}")
    public void edit(@DestinationVariable Long noteId, @Payload NoteEditMessage payload, Principal principal) {
        Long userId = (principal != null) ? Long.parseLong(principal.getName()) : null;
        if (userId == null) {
            throw new RuntimeException("User not logged in");
        }


        System.out.println("Received edit message: " + payload);

        verifyWriteAccess(noteId, userId);

        NoteResponse savedNote = noteService.updateNoteFromWs(noteId, userId, payload.title(), payload.content());

        NoteUpdateMessage updateMessage = new NoteUpdateMessage(
                savedNote.getId(),
                savedNote.getTitle(),
                savedNote.getContent(),
                String.valueOf(userId),
                System.currentTimeMillis()
        );

        messagingTemplate.convertAndSend("/topic/note/" + noteId, updateMessage);
    }

    public record NoteEditMessage(String title, String content) {
    }

    public record NoteUpdateMessage(Long noteId, String title, String content, String author, Long timestamp) {
    }

    private void verifyWriteAccess(Long noteId, Long userId) {
        // Sprawdzenie czy właściciel
        boolean isOwner = noteService.isNoteOwner(noteId, userId);

        if (isOwner) {
            return; // właściciel ma dostęp
        }

        // Sprawdzenie czy ma WRITE permission via share
        boolean hasWritePermission = noteShareRepository.findActiveByNoteIdAndUserId(noteId, userId)
                .map(share -> share.getPermission() == Permission.WRITE)
                .orElse(false);

        if (!hasWritePermission) {
            throw new RuntimeException("No write permission for this note");
        }
    }
}
