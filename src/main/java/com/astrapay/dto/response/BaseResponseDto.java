package com.astrapay.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class BaseResponseDto<T> {
    private UUID requestId = UUID.randomUUID();
    private boolean success;
    private String message;
    private T data;

    public BaseResponseDto(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public BaseResponseDto(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}
