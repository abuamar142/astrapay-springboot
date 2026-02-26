package com.astrapay.controller;

import com.astrapay.dto.response.BaseResponse;
import com.astrapay.dto.request.CreateNoteRequest;
import com.astrapay.dto.request.NotePaginationRequest;
import com.astrapay.dto.response.NoteResponse;
import com.astrapay.dto.request.UpdateNoteRequest;
import com.astrapay.dto.response.PageResponse;
import com.astrapay.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {
    private final NoteService noteService;

    /**
     * Get all notes with pagination, search, and sorting
     * 
     * @param page Page number (default: 0)
     * @param size Page size (default: 10)
     * @param search Search keyword for title/content (optional)
     * @param sortBy Field to sort by: createdAt, updatedAt (default: createdAt)
     * @param sortDirection Sort direction: asc, desc (default: desc)
     */
    @GetMapping
    public BaseResponse<PageResponse<NoteResponse>> getAllNotesWithPagination(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        NotePaginationRequest paginationRequest = NotePaginationRequest.builder()
                .page(page)
                .size(size)
                .search(search)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        
        PageResponse<NoteResponse> response = noteService.getAllNotesWithPagination(paginationRequest);
        return new BaseResponse<>(true, "Successfully retrieved notes", response);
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
