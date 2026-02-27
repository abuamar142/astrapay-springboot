package com.astrapay.service;

import com.astrapay.configuration.mapper.NoteMapper;
import com.astrapay.dto.request.CreateNoteRequestDto;
import com.astrapay.dto.request.NotePaginationRequestDto;
import com.astrapay.dto.request.UpdateNoteRequestDto;
import com.astrapay.dto.response.NoteResponseDto;
import com.astrapay.dto.response.PageResponseDto;
import com.astrapay.entity.Note;
import com.astrapay.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    private static final String TEST_TITLE = "Test Note";
    private static final String TEST_CONTENT = "Test Content";
    private static final String SORT_BY_CREATED_AT = "createdAt";
    
    // Assertion messages
    private static final String MSG_RESULT_NOT_NULL = "Result should not be null";
    private static final String MSG_TITLE_MATCH = "Title should match";
    private static final String MSG_CONTENT_MATCH = "Content should match";
    private static final String MSG_ID_NOT_NULL = "ID should not be null";
    private static final String MSG_ID_MATCH = "ID should match";
    private static final String MSG_CREATED_AT_NOT_NULL = "CreatedAt should not be null";
    private static final String MSG_UPDATED_AT_NOT_NULL = "UpdatedAt should not be null";
    private static final String MSG_THROW_EXCEPTION_NON_EXISTING = "Should throw exception for non-existing ID";
    private static final String MSG_AT_LEAST_2_ITEMS = "Should have at least 2 items";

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
        assertNotNull(result, MSG_RESULT_NOT_NULL);
        assertEquals(TEST_TITLE, result.getTitle(), MSG_TITLE_MATCH);
        assertEquals(TEST_CONTENT, result.getContent(), MSG_CONTENT_MATCH);
        assertNotNull(result.getId(), MSG_ID_NOT_NULL);
        assertNotNull(result.getCreatedAt(), MSG_CREATED_AT_NOT_NULL);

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
        assertNotNull(result, MSG_RESULT_NOT_NULL);
        assertEquals(noteId, result.getId(), MSG_ID_MATCH);
        assertEquals(TEST_TITLE, result.getTitle(), MSG_TITLE_MATCH);
        assertEquals(TEST_CONTENT, result.getContent(), MSG_CONTENT_MATCH);
        assertNotNull(result.getCreatedAt(), MSG_CREATED_AT_NOT_NULL);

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
        assertThrows(RuntimeException.class, () -> noteService.getNoteById(nonExistingId), MSG_THROW_EXCEPTION_NON_EXISTING);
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
        assertNotNull(result, MSG_RESULT_NOT_NULL);
        assertEquals(noteId, result.getId(), MSG_ID_MATCH);
        assertEquals(TEST_TITLE, result.getTitle(), MSG_TITLE_MATCH);
        assertEquals(TEST_CONTENT, result.getContent(), MSG_CONTENT_MATCH);
        assertNotNull(result.getCreatedAt(), MSG_CREATED_AT_NOT_NULL);
        assertNotNull(result.getUpdatedAt(), MSG_UPDATED_AT_NOT_NULL);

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
            MSG_THROW_EXCEPTION_NON_EXISTING
        );
        verify(noteRepository, times(1)).findById(nonExistingId);
        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void shouldReturnPaginatedNotesWhenGetAllNotesWithoutSearchAndSort() {
        // Arrange
        List<Note> notes = createTestNotes();
        NotePaginationRequestDto request = new NotePaginationRequestDto();
        request.setPage(0);
        request.setSize(3);
        request.setSortBy(SORT_BY_CREATED_AT);
        request.setSortDirection("desc");
        
        when(noteRepository.findAll()).thenReturn(notes);
        when(noteMapper.toResponseList(any())).thenReturn(
            notes.subList(0, 3).stream()
                .map(n -> NoteResponseDto.builder()
                    .id(n.getId())
                    .title(n.getTitle())
                    .content(n.getContent())
                    .createdAt(n.getCreatedAt())
                    .build())
                .collect(Collectors.toList())
        );

        // Act
        PageResponseDto<NoteResponseDto> result = noteService.getAllNotesWithPagination(request);

        // Assert
        assertNotNull(result, MSG_RESULT_NOT_NULL);
        assertEquals(3, result.getContent().size(), "Should return 3 items");
        assertEquals(5, result.getTotalElements(), "Total elements should be 5");
        assertEquals(0, result.getPage(), "Page should be 0");
        assertEquals(3, result.getSize(), "Size should be 3");
        
        verify(noteRepository, times(1)).findAll();
        verify(noteMapper, times(1)).toResponseList(any());
    }

    @Test
    void shouldReturnFilteredNotesWhenGetAllNotesWithSearchKeyword() {
        // Arrange
        List<Note> notes = createTestNotesWithDifferentTitles();
        NotePaginationRequestDto request = new NotePaginationRequestDto();
        request.setPage(0);
        request.setSize(10);
        request.setSearch("Important");
        request.setSortBy(SORT_BY_CREATED_AT);
        request.setSortDirection("desc");
        
        List<Note> filteredNotes = notes.stream()
            .filter(n -> n.getTitle().toLowerCase().contains("important"))
            .collect(Collectors.toList());
        
        when(noteRepository.findAll()).thenReturn(notes);
        when(noteMapper.toResponseList(any())).thenReturn(
            filteredNotes.stream()
                .map(n -> NoteResponseDto.builder()
                    .id(n.getId())
                    .title(n.getTitle())
                    .content(n.getContent())
                    .createdAt(n.getCreatedAt())
                    .build())
                .collect(Collectors.toList())
        );

        // Act
        PageResponseDto<NoteResponseDto> result = noteService.getAllNotesWithPagination(request);

        // Assert
        assertNotNull(result, MSG_RESULT_NOT_NULL);
        assertEquals(2, result.getTotalElements(), "Should have 2 filtered results");
        
        verify(noteRepository, times(1)).findAll();
        verify(noteMapper, times(1)).toResponseList(any());
    }

    @Test
    void shouldReturnNotesInAscendingOrderWhenSortDirectionIsAsc() {
        // Arrange
        List<Note> notes = createTestNotesWithDifferentDates();
        NotePaginationRequestDto request = new NotePaginationRequestDto();
        request.setPage(0);
        request.setSize(10);
        request.setSortBy(SORT_BY_CREATED_AT);
        request.setSortDirection("asc");
        
        when(noteRepository.findAll()).thenReturn(notes);
        when(noteMapper.toResponseList(any())).thenAnswer(invocation -> {
            List<Note> sortedNotes = invocation.getArgument(0);
            return sortedNotes.stream()
                .map(n -> NoteResponseDto.builder()
                    .id(n.getId())
                    .title(n.getTitle())
                    .content(n.getContent())
                    .createdAt(n.getCreatedAt())
                    .build())
                .collect(Collectors.toList());
        });

        // Act
        PageResponseDto<NoteResponseDto> result = noteService.getAllNotesWithPagination(request);

        // Assert
        assertNotNull(result, MSG_RESULT_NOT_NULL);
        List<NoteResponseDto> content = result.getContent();
        assertTrue(content.size() >= 2, MSG_AT_LEAST_2_ITEMS);
        
        // Verify ascending order
        for (int i = 0; i < content.size() - 1; i++) {
            assertTrue(
                content.get(i).getCreatedAt().compareTo(content.get(i + 1).getCreatedAt()) <= 0,
                "Notes should be in ascending order by createdAt"
            );
        }
        
        verify(noteRepository, times(1)).findAll();
        verify(noteMapper, times(1)).toResponseList(any());
    }

    @Test
    void shouldReturnNotesInDescendingOrderWhenSortDirectionIsDesc() {
        // Arrange
        List<Note> notes = createTestNotesWithDifferentDates();
        NotePaginationRequestDto request = new NotePaginationRequestDto();
        request.setPage(0);
        request.setSize(10);
        request.setSortBy(SORT_BY_CREATED_AT);
        request.setSortDirection("desc");
        
        when(noteRepository.findAll()).thenReturn(notes);
        when(noteMapper.toResponseList(any())).thenAnswer(invocation -> {
            List<Note> sortedNotes = invocation.getArgument(0);
            return sortedNotes.stream()
                .map(n -> NoteResponseDto.builder()
                    .id(n.getId())
                    .title(n.getTitle())
                    .content(n.getContent())
                    .createdAt(n.getCreatedAt())
                    .build())
                .collect(Collectors.toList());
        });

        // Act
        PageResponseDto<NoteResponseDto> result = noteService.getAllNotesWithPagination(request);

        // Assert
        assertNotNull(result, MSG_RESULT_NOT_NULL);
        List<NoteResponseDto> content = result.getContent();
        assertTrue(content.size() >= 2, MSG_AT_LEAST_2_ITEMS);
        
        // Verify descending order
        for (int i = 0; i < content.size() - 1; i++) {
            assertTrue(
                content.get(i).getCreatedAt().compareTo(content.get(i + 1).getCreatedAt()) >= 0,
                "Notes should be in descending order by createdAt"
            );
        }
        
        verify(noteRepository, times(1)).findAll();
        verify(noteMapper, times(1)).toResponseList(any());
    }

    // Helper methods for creating test data
    private List<Note> createTestNotes() {
        List<Note> notes = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Note n = new Note("Test Note " + i, "Content " + i);
            n.setId(UUID.randomUUID());
            n.setCreatedAt(new Date(System.currentTimeMillis() - (5 - i) * 1000));
            notes.add(n);
        }
        return notes;
    }

    private List<Note> createTestNotesWithDifferentTitles() {
        List<Note> notes = new ArrayList<>();
        
        Note n1 = new Note("Important Task", "Do this first");
        n1.setId(UUID.randomUUID());
        n1.setCreatedAt(new Date());
        notes.add(n1);
        
        Note n2 = new Note("Regular Note", "Normal content");
        n2.setId(UUID.randomUUID());
        n2.setCreatedAt(new Date());
        notes.add(n2);
        
        Note n3 = new Note("Very Important Meeting", "Urgent");
        n3.setId(UUID.randomUUID());
        n3.setCreatedAt(new Date());
        notes.add(n3);
        
        return notes;
    }

    private List<Note> createTestNotesWithDifferentDates() {
        List<Note> notes = new ArrayList<>();
        long now = System.currentTimeMillis();
        
        Note n1 = new Note("Old Note", "Content 1");
        n1.setId(UUID.randomUUID());
        n1.setCreatedAt(new Date(now - 3000));
        notes.add(n1);
        
        Note n2 = new Note("Recent Note", "Content 2");
        n2.setId(UUID.randomUUID());
        n2.setCreatedAt(new Date(now - 1000));
        notes.add(n2);
        
        Note n3 = new Note("Newest Note", "Content 3");
        n3.setId(UUID.randomUUID());
        n3.setCreatedAt(new Date(now));
        notes.add(n3);
        
        return notes;
    }
}
