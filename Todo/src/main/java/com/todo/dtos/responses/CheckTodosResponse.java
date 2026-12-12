package com.todo.dtos.responses;

import com.todo.data.models.Todo;

import java.util.List;

public record CheckTodosResponse(
        List<Todo> todos
) {
}