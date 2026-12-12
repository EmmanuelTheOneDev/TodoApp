package com.todo.services;

import com.todo.dtos.requests.CreateTodoRequest;
import com.todo.dtos.requests.DeleteTodoRequest;
import com.todo.dtos.requests.UpdateTodoRequest;
import com.todo.dtos.responses.CheckTodosResponse;
import com.todo.dtos.responses.CreateTodoResponse;
import com.todo.dtos.responses.DeleteTodoResponse;
import com.todo.dtos.responses.UpdateTodoResponse;

public interface TodoService {

    CreateTodoResponse createTodo(CreateTodoRequest request);

    UpdateTodoResponse updateTodo(UpdateTodoRequest request);

    DeleteTodoResponse deleteTodo(DeleteTodoRequest request);

    CheckTodosResponse checkTodos();

}
