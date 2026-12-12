package com.todo.dtos.responses;

public record UpdateTodoResponse(
        String id,
        boolean status
) {
}
