package com.astrapay.service;

import com.astrapay.configuration.mapper.NoteMapper;
import com.astrapay.dto.request.CreateNoteRequestDto;
import com.astrapay.dto.request.UpdateNoteRequestDto;
import com.astrapay.dto.response.NoteResponseDto;
import com.astrapay.entity.Note;
import com.astrapay.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    private static final String TEST_TITLE = "Test Note";
    private static final String TEST_CONTENT = "Test Content";

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private NoteMapper noteMapper;

    @InjectMocks
    private NoteService noteService;

    private CreateNoteRequestDto requestDto;
    private Note note;
    private NoteResponseDto responseDto;

    private UpdateNoteRequestDto requestUpdateDto;
    private Note noteUpdateDto;
    private NoteResponseDto responseUpdateDto;

    @BeforeEach
    void setUp() {
        // Setup test
        requestDto = new CreateNoteRequestDto();
        requestDto.setTitle(TEST_TITLE);
        requestDto.setContent(TEST_CONTENT);

        note = new Note(TEST_TITLE, TEST_CONTENT);
        note.setId(UUID.randomUUID());
        note.setCreatedAt(new Date());

        responseDto = NoteResponseDto.builder()
                .id(note.getId())
                .title(note.getTitle())
                .content(note.getContent())
                .createdAt(note.getCreatedAt())
                .build();

        requestUpdateDto = new UpdateNoteRequestDto();
        requestUpdateDto.setTitle(TEST_TITLE);
        requestUpdateDto.setContent(TEST_CONTENT);

        noteUpdateDto = new Note(TEST_TITLE, TEST_CONTENT);
        noteUpdateDto.setId(note.getId());
        noteUpdateDto.setCreatedAt(note.getCreatedAt());
        noteUpdateDto.setUpdatedAt(new Date());

        responseUpdateDto = NoteResponseDto.builder()
                .id(noteUpdateDto.getId())
                .title(noteUpdateDto.getTitle())
                .content(noteUpdateDto.getContent())
                .createdAt(noteUpdateDto.getCreatedAt())
                .updatedAt(noteUpdateDto.getUpdatedAt())
                .build();
    }

    @Test
    void shouldReturnNoteResponseDtoWhenCreateNoteWithValidRequest() {
        // Arrange
        when(noteRepository.save(any(Note.class))).thenReturn(note);
        when(noteMapper.toResponse(any(Note.class))).thenReturn(responseDto);

        // Act
        NoteResponseDto result = noteService.createNote(requestDto);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(TEST_TITLE, result.getTitle(), "Title should match");
        assertEquals(TEST_CONTENT, result.getContent(), "Content should match");
        assertNotNull(result.getId(), "ID should not be null");
        assertNotNull(result.getCreatedAt(), "CreatedAt should not be null");

        // Verify interactions
        verify(noteRepository, times(1)).save(any(Note.class));
        verify(noteMapper, times(1)).toResponse(any(Note.class));
    }

    @Test
    void shouldCallRepositorySaveWithCorrectDataWhenCreateNote() {
        // Arrange
        when(noteRepository.save(any(Note.class))).thenReturn(note);
        when(noteMapper.toResponse(any(Note.class))).thenReturn(responseDto);

        // Act
        noteService.createNote(requestDto);

        // Assert
        verify(noteRepository).save(argThat(savedNote -> 
            savedNote.getTitle().equals(TEST_TITLE) &&
            savedNote.getContent().equals(TEST_CONTENT)
        ));
    }

    @Test
    void shouldReturnNoteResponseDtoWithCorrectDataWhenGetNoteById() {
        // Arrange
        UUID noteId = note.getId();
        when(noteRepository.findById(noteId)).thenReturn(Optional.of(note));
        when(noteMapper.toResponse(any(Note.class))).thenReturn(responseDto);

        // Act
        NoteResponseDto result = noteService.getNoteById(noteId);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(noteId, result.getId(), "ID should match");
        assertEquals(TEST_TITLE, result.getTitle(), "Title should match");
        assertEquals(TEST_CONTENT, result.getContent(), "Content should match");
        assertNotNull(result.getCreatedAt(), "CreatedAt should not be null");

        // Verify interactions
        verify(noteRepository, times(1)).findById(noteId);
        verify(noteMapper, times(1)).toResponse(any(Note.class));
    }

    @Test
    void shouldThrowExceptionWhenGetNoteByIdWithNonExistingId() {
        // Arrange
        UUID nonExistingId = UUID.randomUUID();
        when(noteRepository.findById(nonExistingId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> noteService.getNoteById(nonExistingId), "Should throw RuntimeException for non-existing ID");
        verify(noteRepository, times(1)).findById(nonExistingId);
    }

    @Test
    void shouldReturnNoteResponseDtoWithCorrectDataWhenUpdateNote() {
        // Arrange
        UUID noteId = note.getId();
        when(noteRepository.findById(noteId)).thenReturn(Optional.of(note));
        when(noteRepository.save(any(Note.class))).thenReturn(noteUpdateDto);
        when(noteMapper.toResponse(any(Note.class))).thenReturn(responseUpdateDto);

        // Act
        NoteResponseDto result = noteService.updateNote(noteId, requestUpdateDto);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(noteId, result.getId(), "ID should match");
        assertEquals(TEST_TITLE, result.getTitle(), "Title should match");
        assertEquals(TEST_CONTENT, result.getContent(), "Content should match");
        assertNotNull(result.getCreatedAt(), "CreatedAt should not be null");
        assertNotNull(result.getUpdatedAt(), "UpdatedAt should not be null");

        // Verify interactions
        verify(noteRepository, times(1)).findById(noteId);
        verify(noteRepository, times(1)).save(any(Note.class));
        verify(noteMapper, times(1)).toResponse(any(Note.class));
    }

    @Test
    void shouldMarkNoteAsDeletedWhenSoftDeleteWithValidId() {
        // Arrange
        UUID noteId = note.getId();
        when(noteRepository.findById(noteId)).thenReturn(Optional.of(note));
        when(noteRepository.save(any(Note.class))).thenReturn(note);

        // Act
        noteService.softDeleteNote(noteId);

        // Assert
        verify(noteRepository, times(1)).findById(noteId);
        verify(noteRepository).save(argThat(savedNote -> 
            savedNote.getId().equals(noteId) &&
            savedNote.getDeletedAt() != null
        ));
    }

    @Test
    void shouldThrowNotFoundExceptionWhenSoftDeleteWithInvalidId() {
        // Arrange
        UUID nonExistingId = UUID.randomUUID();
        when(noteRepository.findById(nonExistingId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> 
            noteService.softDeleteNote(nonExistingId), 
            "Should throw exception for non-existing ID"
        );
        verify(noteRepository, times(1)).findById(nonExistingId);
        verify(noteRepository, never()).save(any(Note.class));
    }
}
