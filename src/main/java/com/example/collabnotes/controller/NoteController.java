package com.example.collabnotes.controller;

import com.example.collabnotes.dto.*;
import com.example.collabnotes.service.NoteService;
import com.example.collabnotes.service.NoteShareService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {
    private final NoteService noteService;
    private final NoteShareService noteShareService;

    @GetMapping
    public List<NoteResponse> getAllNotes() {
        return noteService.getAllNotes();
    }

    @PatchMapping("/{noteId}/share")
    public void shareNote(@PathVariable Long noteId, @Valid @RequestBody NoteShareRequest noteShareRequest) {
        System.out.println("Getting note by id: " + noteId);
        noteShareService.shareNote(noteId, noteShareRequest);
    }

    @DeleteMapping("/{noteId}/delete-share/{userId}")
    public void deleteNoteShare(@PathVariable Long noteId, @PathVariable Long userId) {
        noteShareService.deleteNoteShare(noteId, userId);
    }

    @GetMapping("/{noteId}")
    public NoteResponse getNoteById(@PathVariable Long noteId) {
        return noteService.getNoteById(noteId);
    }

    @PatchMapping("/{noteId}")
    public NoteResponse updateNote(@PathVariable Long noteId, @Valid @RequestBody UpdateNoteRequest updateNoteRequest) {
        return noteService.updateNote(noteId, updateNoteRequest);
    }

    @PostMapping("/{noteId}/tags/{tagId}")
    public void toggleUserNoteTag(@PathVariable Long noteId, @PathVariable Long tagId) {
        noteService.toggleUserNoteTag(noteId, tagId);
    }

    @PostMapping("/{noteId}/favorite")
    public void toggleFavoriteNote(@PathVariable Long noteId) {
        noteService.toggleFavoriteNote(noteId);
    }


    @PostMapping
    public NoteResponse createNote(@RequestBody CreateNoteRequest createNoteRequest) {
        return noteService.createNote(createNoteRequest);
    }


    @DeleteMapping("/{noteId}")
    public void deleteNoteById(@PathVariable Long noteId) {
        noteService.deleteNoteById(noteId);
    }
}
