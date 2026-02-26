package com.astrapay.service;

import com.astrapay.dto.request.CreateNoteRequest;
import com.astrapay.dto.request.NotePaginationRequest;
import com.astrapay.dto.response.NoteResponse;
import com.astrapay.dto.request.UpdateNoteRequest;
import com.astrapay.dto.response.PageResponse;
import com.astrapay.entity.Note;
import com.astrapay.exception.NoteNotFoundException;
import com.astrapay.mapper.NoteMapper;
import com.astrapay.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final NoteMapper noteMapper;

    @Override
    public PageResponse<NoteResponse> getAllNotesWithPagination(NotePaginationRequest request) {
        List<Note> allNotes = noteRepository.findAll().stream()
                .filter(note -> note.getDeletedAt() == null)
                .collect(Collectors.toList());
        
        if (request.getSearch() != null && !request.getSearch().trim().isEmpty()) {
            String searchLower = request.getSearch().toLowerCase().trim();
            allNotes = allNotes.stream()
                    .filter(note -> 
                        note.getTitle().toLowerCase().contains(searchLower) ||
                        note.getContent().toLowerCase().contains(searchLower)
                    )
                    .collect(Collectors.toList());
        }
        
        Comparator<Note> comparator = getComparator(request.getSortBy(), request.getSortDirection());
        allNotes = allNotes.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
        
        long totalElements = allNotes.size();
        int page = request.getPage();
        int size = request.getSize();
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, allNotes.size());
        
        List<Note> pageContent = fromIndex < allNotes.size() 
                ? allNotes.subList(fromIndex, toIndex)
                : List.of();
        
        List<NoteResponse> responseList = noteMapper.toResponseList(pageContent);
        
        return PageResponse.of(responseList, page, size, totalElements);
    }
    
    private Comparator<Note> getComparator(String sortBy, String sortDirection) {
        Comparator<Note> comparator;
        
        switch (sortBy) {
            case "updatedAt":
                comparator = Comparator.comparing(note -> 
                    note.getUpdatedAt() != null ? note.getUpdatedAt() : note.getCreatedAt()
                );
                break;
            case "createdAt":
            default:
                comparator = Comparator.comparing(Note::getCreatedAt);
                break;
        }
        
        if ("asc".equalsIgnoreCase(sortDirection)) {
            return comparator;
        } else {
            return comparator.reversed();
        }
    }

    @Override
    public NoteResponse getNoteById(UUID id) {
        Note note = noteRepository.findById(id)
                .filter(note1 -> note1.getDeletedAt() == null)
                .orElseThrow(() -> new NoteNotFoundException(id));
        return noteMapper.toResponse(note);
    }

    @Override
    public NoteResponse createNote(CreateNoteRequest request) {
        Note newNote = new Note(request.getTitle(), request.getContent());
        Note savedNote = noteRepository.save(newNote);
        return noteMapper.toResponse(savedNote);
    }

    @Override
    public NoteResponse updateNote(UUID id, UpdateNoteRequest request) {
        Note existingNote = noteRepository.findById(id)
                .filter(note -> note.getDeletedAt() == null)
                .orElseThrow(() -> new NoteNotFoundException(id));
        
        existingNote.setTitle(request.getTitle());
        existingNote.setContent(request.getContent());
        existingNote.setUpdatedAt(new Date());
        
        Note updatedNote = noteRepository.save(existingNote);
        return noteMapper.toResponse(updatedNote);
    }

    @Override
    public void softDeleteNote(UUID id) {
        Note existingNote = noteRepository.findById(id)
                .filter(note -> note.getDeletedAt() == null)
                .orElseThrow(() -> new NoteNotFoundException(id));
        
        existingNote.setDeletedAt(new Date());
        noteRepository.save(existingNote);
    }
}
