package com.astrapay.repository;

import com.astrapay.entity.Note;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteRepository {

    List<Note> findAll();

    Optional<Note> findById(UUID id);

    Note save(Note note);
}
