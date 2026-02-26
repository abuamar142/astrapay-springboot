package com.astrapay.controller;

import com.astrapay.dto.CreateNoteRequest;
import com.astrapay.dto.UpdateNoteRequest;
import com.astrapay.entity.Note;
import com.astrapay.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {
    private final NoteService noteService;

    @GetMapping
    public List<Note> getAllNotes() {
        return noteService.getAllNotes();
    }

    @GetMapping("/{id}")
    public Note getNoteById(@PathVariable UUID id) {
        return noteService.getNoteById(id);
    }

    @PostMapping
    public Note createNote(@RequestBody CreateNoteRequest request) {
        return noteService.createNote(request);
    }

    @PutMapping("/{id}")
    public Note updateNote(@PathVariable UUID id, @RequestBody UpdateNoteRequest request) {
        return noteService.updateNote(id, request);
    }

    @DeleteMapping("/{id}")
    public boolean softDeleteNote(@PathVariable UUID id) {
        return noteService.softDeleteNote(id);
    }
}
