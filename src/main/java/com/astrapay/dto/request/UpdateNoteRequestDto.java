package com.astrapay.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class UpdateNoteRequestDto {
    
    @NotBlank(message = "Title tidak boleh kosong")
    @Size(min = 3, max = 100, message = "Title harus antara 3-100 karakter")
    private String title;
    
    @NotBlank(message = "Content tidak boleh kosong")
    @Size(min = 1, max = 1000, message = "Content maksimal 1000 karakter")
    private String content;
}
