package com.astrapay.controller;

import com.astrapay.dto.response.BaseResponseDto;
import com.astrapay.dto.request.CreateNoteRequestDto;
import com.astrapay.dto.request.NotePaginationRequestDto;
import com.astrapay.dto.response.NoteResponseDto;
import com.astrapay.dto.request.UpdateNoteRequestDto;
import com.astrapay.dto.response.PageResponseDto;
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
    public BaseResponseDto<PageResponseDto<NoteResponseDto>> getAllNotesWithPagination(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {
        
        NotePaginationRequestDto paginationRequest = NotePaginationRequestDto.builder()
                .page(page)
                .size(size)
                .search(search)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        
        PageResponseDto<NoteResponseDto> response = noteService.getAllNotesWithPagination(paginationRequest);
        return new BaseResponseDto<>(true, "Successfully retrieved notes", response);
    }

    @GetMapping("/{id}")
    public BaseResponseDto<NoteResponseDto> getNoteById(@PathVariable UUID id) {
        NoteResponseDto note = noteService.getNoteById(id);
        return new BaseResponseDto<>(true, "Successfully retrieved note", note);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponseDto<NoteResponseDto> createNote(@Valid @RequestBody CreateNoteRequestDto request) {
        NoteResponseDto note = noteService.createNote(request);
        return new BaseResponseDto<>(true, "Successfully created note", note);
    }

    @PutMapping("/{id}")
    public BaseResponseDto<NoteResponseDto> updateNote(
            @PathVariable UUID id, 
            @Valid @RequestBody UpdateNoteRequestDto request) {
        NoteResponseDto note = noteService.updateNote(id, request);
        return new BaseResponseDto<>(true, "Successfully updated note", note);
    }

    @DeleteMapping("/{id}")
    public BaseResponseDto<Void> softDeleteNote(@PathVariable UUID id) {
        noteService.softDeleteNote(id);
        return new BaseResponseDto<>(true, "Successfully deleted note");
    }
}
