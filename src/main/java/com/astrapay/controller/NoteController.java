package com.astrapay.controller;

import com.astrapay.dto.BaseResponse;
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
    public BaseResponse<List<Note>> getAllNotes() {
        List<Note> notes = noteService.getAllNotes();
        return new BaseResponse<>(true, "Successfully retrieved notes", notes);
    }

    @GetMapping("/{id}")
    public BaseResponse<Note> getNoteById(@PathVariable UUID id) {
        Note note = noteService.getNoteById(id);
        return new BaseResponse<>(true, "Successfully retrieved note", note);
    }

    @PostMapping
    public BaseResponse<Note> createNote(@RequestBody CreateNoteRequest request) {
        Note note = noteService.createNote(request);
        return new BaseResponse<>(true, "Successfully created note", note);
    }

    @PutMapping("/{id}")
    public BaseResponse<Note> updateNote(@PathVariable UUID id, @RequestBody UpdateNoteRequest request) {
        Note note = noteService.updateNote(id, request);
        return new BaseResponse<>(true, "Successfully updated note", note);
    }

    @DeleteMapping("/{id}")
    public BaseResponse<Boolean> softDeleteNote(@PathVariable UUID id) {
        noteService.softDeleteNote(id);
        return new BaseResponse<>(true, "Successfully deleted note", true);
    }
}
