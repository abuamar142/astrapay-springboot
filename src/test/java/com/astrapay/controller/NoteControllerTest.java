package com.astrapay.controller;

import com.astrapay.dto.request.CreateNoteRequestDto;
import com.astrapay.dto.request.UpdateNoteRequestDto;
import com.astrapay.dto.response.NoteResponseDto;
import com.astrapay.exception.NoteNotFoundException;
import com.astrapay.service.NoteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NoteController.class)
class NoteControllerTest {

    private static final String TEST_TITLE = "Test Note";
    private static final String TEST_CONTENT = "Test Content";
    private static final String UPDATED_TITLE = "Updated Title";
    private static final String UPDATED_CONTENT = "Updated Content";
    private static final String NOTES_ENDPOINT = "/notes";
    private static final String NOTES_BY_ID_ENDPOINT = "/notes/{id}";
    private static final String JSON_PATH_SUCCESS = "$.success";
    private static final String JSON_PATH_MESSAGE = "$.message";
    private static final String JSON_PATH_DATA_ID = "$.data.id";
    private static final String JSON_PATH_DATA_TITLE = "$.data.title";
    private static final String JSON_PATH_DATA_CONTENT = "$.data.content";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NoteService noteService;

    @Test
    void shouldReturn201WhenCreateNoteWithValidRequest() throws Exception {
        // Arrange
        CreateNoteRequestDto request = new CreateNoteRequestDto();
        request.setTitle(TEST_TITLE);
        request.setContent(TEST_CONTENT);

        NoteResponseDto response = NoteResponseDto.builder()
                .id(UUID.randomUUID())
                .title(TEST_TITLE)
                .content(TEST_CONTENT)
                .createdAt(new Date())
                .build();

        when(noteService.createNote(any(CreateNoteRequestDto.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post(NOTES_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(true))
                .andExpect(jsonPath(JSON_PATH_MESSAGE).value("Successfully created note"))
                .andExpect(jsonPath(JSON_PATH_DATA_TITLE).value(TEST_TITLE))
                .andExpect(jsonPath(JSON_PATH_DATA_CONTENT).value(TEST_CONTENT))
                .andExpect(jsonPath(JSON_PATH_DATA_ID).exists());

        verify(noteService, times(1)).createNote(any(CreateNoteRequestDto.class));
    }

    @Test
    void shouldReturn400WhenCreateNoteWithBlankTitle() throws Exception {
        // Arrange
        CreateNoteRequestDto request = new CreateNoteRequestDto();
        request.setTitle("");
        request.setContent(TEST_CONTENT);

        // Act & Assert
        mockMvc.perform(post(NOTES_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, never()).createNote(any(CreateNoteRequestDto.class));
    }

    @Test
    void shouldReturn400WhenCreateNoteWithTitleTooShort() throws Exception {
        // Arrange
        CreateNoteRequestDto request = new CreateNoteRequestDto();
        request.setTitle("ab");
        request.setContent(TEST_CONTENT);

        // Act & Assert
        mockMvc.perform(post(NOTES_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, never()).createNote(any(CreateNoteRequestDto.class));
    }

    @Test
    void shouldReturn400WhenCreateNoteWithBlankContent() throws Exception {
        // Arrange
        CreateNoteRequestDto request = new CreateNoteRequestDto();
        request.setTitle("Test Title");
        request.setContent("");

        // Act & Assert
        mockMvc.perform(post(NOTES_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, never()).createNote(any(CreateNoteRequestDto.class));
    }

    @Test
    void shouldReturn200WhenGetNoteByIdWithValidId() throws Exception {
        // Arrange
        UUID noteId = UUID.randomUUID();
        NoteResponseDto response = NoteResponseDto.builder()
                .id(noteId)
                .title(TEST_TITLE)
                .content(TEST_CONTENT)
                .createdAt(new Date())
                .build();

        when(noteService.getNoteById(noteId)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get(NOTES_BY_ID_ENDPOINT, noteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(true))
                .andExpect(jsonPath(JSON_PATH_MESSAGE).value("Successfully retrieved note"))
                .andExpect(jsonPath(JSON_PATH_DATA_ID).value(noteId.toString()))
                .andExpect(jsonPath(JSON_PATH_DATA_TITLE).value(TEST_TITLE))
                .andExpect(jsonPath(JSON_PATH_DATA_CONTENT).value(TEST_CONTENT));

        verify(noteService, times(1)).getNoteById(noteId);
    }

    @Test
    void shouldReturn404WhenGetNoteByIdWithInvalidId() throws Exception {
        // Arrange
        UUID nonExistingId = UUID.randomUUID();
        when(noteService.getNoteById(nonExistingId)).thenThrow(new NoteNotFoundException(nonExistingId));

        // Act & Assert
        mockMvc.perform(get(NOTES_BY_ID_ENDPOINT, nonExistingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, times(1)).getNoteById(nonExistingId);
    }

    @Test
    void shouldReturn200WhenUpdateNoteWithValidIdAndRequest() throws Exception {
        // Arrange
        UUID noteId = UUID.randomUUID();
        UpdateNoteRequestDto request = new UpdateNoteRequestDto();
        request.setTitle(UPDATED_TITLE);
        request.setContent(UPDATED_CONTENT);

        NoteResponseDto response = NoteResponseDto.builder()
                .id(noteId)
                .title(UPDATED_TITLE)
                .content(UPDATED_CONTENT)
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        when(noteService.updateNote(eq(noteId), any(UpdateNoteRequestDto.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(put(NOTES_BY_ID_ENDPOINT, noteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(true))
                .andExpect(jsonPath(JSON_PATH_MESSAGE).value("Successfully updated note"))
                .andExpect(jsonPath(JSON_PATH_DATA_ID).value(noteId.toString()))
                .andExpect(jsonPath(JSON_PATH_DATA_TITLE).value(UPDATED_TITLE))
                .andExpect(jsonPath(JSON_PATH_DATA_CONTENT).value(UPDATED_CONTENT));

        verify(noteService, times(1)).updateNote(eq(noteId), any(UpdateNoteRequestDto.class));
    }

    @Test
    void shouldReturn404WhenUpdateNoteWithInvalidId() throws Exception {
        // Arrange
        UUID nonExistingId = UUID.randomUUID();
        UpdateNoteRequestDto request = new UpdateNoteRequestDto();
        request.setTitle(UPDATED_TITLE);
        request.setContent(UPDATED_CONTENT);

        when(noteService.updateNote(eq(nonExistingId), any(UpdateNoteRequestDto.class)))
                .thenThrow(new NoteNotFoundException(nonExistingId));

        // Act & Assert
        mockMvc.perform(put(NOTES_BY_ID_ENDPOINT, nonExistingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, times(1)).updateNote(eq(nonExistingId), any(UpdateNoteRequestDto.class));
    }

    @Test
    void shouldReturn200WhenDeleteNoteWithValidId() throws Exception {
        // Arrange
        UUID noteId = UUID.randomUUID();
        doNothing().when(noteService).softDeleteNote(noteId);

        // Act & Assert
        mockMvc.perform(delete(NOTES_BY_ID_ENDPOINT, noteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(true))
                .andExpect(jsonPath(JSON_PATH_MESSAGE).value("Successfully deleted note"));

        verify(noteService, times(1)).softDeleteNote(noteId);
    }

    @Test
    void shouldReturn404WhenDeleteNoteWithInvalidId() throws Exception {
        // Arrange
        UUID nonExistingId = UUID.randomUUID();
        doThrow(new NoteNotFoundException(nonExistingId)).when(noteService).softDeleteNote(nonExistingId);

        // Act & Assert
        mockMvc.perform(delete(NOTES_BY_ID_ENDPOINT, nonExistingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, times(1)).softDeleteNote(nonExistingId);
    }

    @Test
    void shouldReturn400WhenUpdateNoteWithBlankTitle() throws Exception {
        // Arrange
        UUID noteId = UUID.randomUUID();
        UpdateNoteRequestDto request = new UpdateNoteRequestDto();
        request.setTitle("");
        request.setContent(TEST_CONTENT);

        // Act & Assert
        mockMvc.perform(put(NOTES_BY_ID_ENDPOINT, noteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, never()).updateNote(any(UUID.class), any(UpdateNoteRequestDto.class));
    }

    @Test
    void shouldReturn400WhenUpdateNoteWithTitleTooShort() throws Exception {
        // Arrange
        UUID noteId = UUID.randomUUID();
        UpdateNoteRequestDto request = new UpdateNoteRequestDto();
        request.setTitle("ab");
        request.setContent(TEST_CONTENT);

        // Act & Assert
        mockMvc.perform(put(NOTES_BY_ID_ENDPOINT, noteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, never()).updateNote(any(UUID.class), any(UpdateNoteRequestDto.class));
    }

    @Test
    void shouldReturn400WhenUpdateNoteWithBlankContent() throws Exception {
        // Arrange
        UUID noteId = UUID.randomUUID();
        UpdateNoteRequestDto request = new UpdateNoteRequestDto();
        request.setTitle(UPDATED_TITLE);
        request.setContent("");

        // Act & Assert
        mockMvc.perform(put(NOTES_BY_ID_ENDPOINT, noteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath(JSON_PATH_SUCCESS).value(false));

        verify(noteService, never()).updateNote(any(UUID.class), any(UpdateNoteRequestDto.class));
    }
}
