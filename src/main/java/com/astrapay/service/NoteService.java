package com.astrapay.service;

import com.astrapay.dto.CreateNoteRequest;
import com.astrapay.dto.UpdateNoteRequest;
import com.astrapay.entity.Note;

import java.util.List;
import java.util.UUID;

public interface NoteService {

    List<Note> getAllNotes();

    Note getNoteById(UUID id);

    Note createNote(CreateNoteRequest request);

    Note updateNote(UUID id, UpdateNoteRequest request);

    void softDeleteNote(UUID id);
}
