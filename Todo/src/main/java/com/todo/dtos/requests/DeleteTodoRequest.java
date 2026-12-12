package com.todo.dtos.requests;

import jakarta.validation.constraints.NotBlank;

public record DeleteTodoRequest(
        @NotBlank(message = "Id is required")
        String id
) {
}
