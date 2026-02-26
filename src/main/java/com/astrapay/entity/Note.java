package com.astrapay.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Note {
    UUID id = UUID.randomUUID();
    String title;
    String content;
    Date createdAt = new Date();
    Date updatedAt = null;
    Date deletedAt = null;

    public Note(String title, String content) {
        this.title = title;
        this.content = content;
    }
}
