package com.astrapay.configuration.mapper;

import com.astrapay.dto.response.NoteResponseDto;
import com.astrapay.entity.Note;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NoteMapper {
    
    public NoteResponseDto toResponse(Note note) {
        if (note == null) {
            return null;
        }
        
        return NoteResponseDto.builder()
                .id(note.getId())
                .title(note.getTitle())
                .content(note.getContent())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
    
    public List<NoteResponseDto> toResponseList(List<Note> notes) {
        if (notes == null) {
            return null;
        }
        
        return notes.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
