package com.astrapay.controller;

import com.astrapay.dto.response.BaseResponse;
import com.astrapay.dto.request.CreateNoteRequest;
import com.astrapay.dto.response.NoteResponse;
import com.astrapay.dto.request.UpdateNoteRequest;
import com.astrapay.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {
    private final NoteService noteService;

    @GetMapping
    public BaseResponse<List<NoteResponse>> getAllNotes() {
        List<NoteResponse> notes = noteService.getAllNotes();
        return new BaseResponse<>(true, "Successfully retrieved notes", notes);
    }

    @GetMapping("/{id}")
    public BaseResponse<NoteResponse> getNoteById(@PathVariable UUID id) {
        NoteResponse note = noteService.getNoteById(id);
        return new BaseResponse<>(true, "Successfully retrieved note", note);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponse<NoteResponse> createNote(@Valid @RequestBody CreateNoteRequest request) {
        NoteResponse note = noteService.createNote(request);
        return new BaseResponse<>(true, "Successfully created note", note);
    }

    @PutMapping("/{id}")
    public BaseResponse<NoteResponse> updateNote(
            @PathVariable UUID id, 
            @Valid @RequestBody UpdateNoteRequest request) {
        NoteResponse note = noteService.updateNote(id, request);
        return new BaseResponse<>(true, "Successfully updated note", note);
    }

    @DeleteMapping("/{id}")
    public BaseResponse<Void> softDeleteNote(@PathVariable UUID id) {
        noteService.softDeleteNote(id);
        return new BaseResponse<>(true, "Successfully deleted note");
    }
}
