package com.astrapay.service;

import com.astrapay.dto.CreateNoteRequest;
import com.astrapay.dto.UpdateNoteRequest;
import com.astrapay.entity.Note;
import com.astrapay.exception.NoteNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NoteService {
    private final List<Note> notes = new ArrayList<>();

    public List<Note> getAllNotes() {
        return notes.stream().filter(note -> note.getDeletedAt() == null).collect(Collectors.toList());
    }

    public Note getNoteById(UUID id) {
        return notes.stream()
                .filter(note -> note.getDeletedAt() == null)
                .filter(note -> note.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoteNotFoundException(id));
    }

    public Note createNote(CreateNoteRequest request) {
        Note newNote = new Note(request.getTitle(), request.getContent());

        notes.add(newNote);

        return newNote;
    }

    public Note updateNote(UUID id, UpdateNoteRequest request) {
        Note existingNote = getNoteById(id);
        existingNote.setTitle(request.getTitle());
        existingNote.setContent(request.getContent());
        existingNote.setUpdatedAt(new Date());
        return existingNote;
    }

    public boolean softDeleteNote(UUID id) {
        Note existingNote = getNoteById(id);
        existingNote.setDeletedAt(new Date());
        return true;
    }
}
