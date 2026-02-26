package com.astrapay.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotePaginationRequestDto {
    
    @Min(value = 0, message = "Page must >= 0")
    @Builder.Default
    private Integer page = 0;
    
    @Min(value = 1, message = "Size must >= 1")
    @Builder.Default
    private Integer size = 10;
    
    private String search;
    
    @Builder.Default
    private String sortBy = "createdAt";
    
    @Builder.Default
    private String sortDirection = "desc";
}
