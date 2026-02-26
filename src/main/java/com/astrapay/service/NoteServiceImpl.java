package com.astrapay.service;

import com.astrapay.dto.CreateNoteRequest;
import com.astrapay.dto.UpdateNoteRequest;
import com.astrapay.entity.Note;
import com.astrapay.exception.NoteNotFoundException;
import com.astrapay.repository.NoteRepository;
import lombok.NonNull;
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

    @Override
    public List<Note> getAllNotes() {
        return noteRepository.findAll().stream()
                .filter(note -> note.getDeletedAt() == null)
                .collect(Collectors.toList());
    }

    @Override
    public Note getNoteById(UUID id) {
        return noteRepository.findById(id)
                .filter(note -> note.getDeletedAt() == null)
                .orElseThrow(() -> new NoteNotFoundException(id));
    }

    @Override
    public Note createNote(@NonNull CreateNoteRequest request) {
        Note newNote = new Note(request.getTitle(), request.getContent());
        return noteRepository.save(newNote);
    }

    @Override
    public Note updateNote(UUID id, @NonNull UpdateNoteRequest request) {
        Note existingNote = getNoteById(id);
        existingNote.setTitle(request.getTitle());
        existingNote.setContent(request.getContent());
        existingNote.setUpdatedAt(new Date());
        return noteRepository.save(existingNote);
    }

    @Override
    public void softDeleteNote(UUID id) {
        Note existingNote = getNoteById(id);
        existingNote.setDeletedAt(new Date());
        noteRepository.save(existingNote);
    }
}
