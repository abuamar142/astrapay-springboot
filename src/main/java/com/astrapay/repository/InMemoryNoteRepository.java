package com.astrapay.repository;

import com.astrapay.entity.Note;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class InMemoryNoteRepository implements NoteRepository {

    private final List<Note> notes = new CopyOnWriteArrayList<>();

    @Override
    public List<Note> findAll() {
        return new ArrayList<>(notes);
    }

    @Override
    public Optional<Note> findById(UUID id) {
        return notes.stream()
                .filter(note -> note.getId().equals(id))
                .findFirst();
    }

    @Override
    public Note save(Note note) {
        notes.removeIf(existing -> existing.getId().equals(note.getId()));
        notes.add(note);
        return note;
    }
}
