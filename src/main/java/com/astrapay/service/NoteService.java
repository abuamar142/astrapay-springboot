package com.astrapay.service;

import com.astrapay.dto.request.CreateNoteRequest;
import com.astrapay.dto.response.NoteResponse;
import com.astrapay.dto.request.UpdateNoteRequest;

import java.util.List;
import java.util.UUID;

public interface NoteService {

    List<NoteResponse> getAllNotes();

    NoteResponse getNoteById(UUID id);

    NoteResponse createNote(CreateNoteRequest request);

    NoteResponse updateNote(UUID id, UpdateNoteRequest request);

    void softDeleteNote(UUID id);
}
