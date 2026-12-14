package com.todo.controllers;

import com.todo.dtos.requests.CreateTodoRequest;
import com.todo.dtos.requests.DeleteTodoRequest;
import com.todo.dtos.requests.UpdateTodoRequest;
import com.todo.dtos.responses.ApiResponse;
import com.todo.dtos.responses.CheckTodosResponse;
import com.todo.dtos.responses.CreateTodoResponse;
import com.todo.dtos.responses.DeleteTodoResponse;
import com.todo.dtos.responses.UpdateTodoResponse;
import com.todo.services.TodoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/Todo")
public class TodoControllers {
    private final TodoService  todoService;

    public TodoControllers(TodoService  todoService) {
        this.todoService = todoService;
    }

    @GetMapping("/check")
    public ResponseEntity<ApiResponse> checkTodos() {
        CheckTodosResponse response = todoService.checkTodos();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse(true, response));
    }

    @PostMapping("/new")
    public ResponseEntity<ApiResponse> createTodo(@RequestBody @Valid CreateTodoRequest request){
        CreateTodoResponse response = todoService.createTodo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body( new ApiResponse(true,response));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse> updateTodo(@RequestBody @Valid UpdateTodoRequest request){
        UpdateTodoResponse response = todoService.updateTodo(request);
        return ResponseEntity.status(HttpStatus.OK).body( new ApiResponse(true,response));
    }

    @PostMapping("/delete")
    public ResponseEntity<ApiResponse> deleteTodo(@RequestBody @Valid DeleteTodoRequest request){
        DeleteTodoResponse response = todoService.deleteTodo(request);
        return  ResponseEntity.status(HttpStatus.OK).body( new ApiResponse(true,response));
    }
}
