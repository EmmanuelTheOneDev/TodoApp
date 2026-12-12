package com.todo.dtos.requests;

import jakarta.validation.constraints.NotBlank;

public record UpdateTodoRequest(
        @NotBlank(message = "Id is required")
        String id,
        String title,
        String description
) {
}
