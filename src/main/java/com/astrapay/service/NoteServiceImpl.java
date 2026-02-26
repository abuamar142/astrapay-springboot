package com.astrapay.service;

import com.astrapay.dto.request.CreateNoteRequest;
import com.astrapay.dto.response.NoteResponse;
import com.astrapay.dto.request.UpdateNoteRequest;
import com.astrapay.entity.Note;
import com.astrapay.exception.NoteNotFoundException;
import com.astrapay.mapper.NoteMapper;
import com.astrapay.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
    public List<NoteResponse> getAllNotes() {
        List<Note> notes = noteRepository.findAll().stream()
                .filter(note -> note.getDeletedAt() == null)
                .collect(Collectors.toList());
        return noteMapper.toResponseList(notes);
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
