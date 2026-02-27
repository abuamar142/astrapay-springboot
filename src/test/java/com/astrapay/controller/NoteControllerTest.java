package com.astrapay.controller;

import com.astrapay.dto.request.CreateNoteRequestDto;
import com.astrapay.dto.response.NoteResponseDto;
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
    private static final String NOTES_ENDPOINT = "/notes";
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
}
