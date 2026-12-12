package com.todo.services;

import com.todo.data.models.Todo;
import com.todo.data.repository.TodoRepository;
import com.todo.dtos.requests.CreateTodoRequest;
import com.todo.dtos.requests.DeleteTodoRequest;
import com.todo.dtos.requests.UpdateTodoRequest;
import com.todo.dtos.responses.CheckTodosResponse;
import com.todo.dtos.responses.CreateTodoResponse;
import com.todo.dtos.responses.DeleteTodoResponse;
import com.todo.dtos.responses.UpdateTodoResponse;
import com.todo.exceptions.TodoNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;


@Service
public class TodoServiceImpl implements TodoService {
    private final TodoRepository  todoRepository;

    public TodoServiceImpl(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    public CreateTodoResponse createTodo(CreateTodoRequest request) {
        Todo newTodo = new Todo();
        newTodo.setTitle(request.title());
        newTodo.setDescription(request.description());
        newTodo.setCreatedAt(Date.from(Instant.now()));
        newTodo.setUpdatedAt(Date.from(Instant.now()));

        Todo savedTodo = todoRepository.save(newTodo);

        return new CreateTodoResponse(savedTodo.getId());
    }

    @Override
    public UpdateTodoResponse updateTodo(UpdateTodoRequest request) {
        Todo foundTodo = findTodo(request.id());
        foundTodo.setTitle(request.title());
        foundTodo.setDescription(request.description());
        foundTodo.setUpdatedAt(Date.from(Instant.now()));

        Todo savedTodo = todoRepository.save(foundTodo);

        return  new UpdateTodoResponse(savedTodo.getId(), true);
    }

    @Override
    public DeleteTodoResponse deleteTodo(DeleteTodoRequest request) {
        Todo foundTodo = findTodo(request.id());

        todoRepository.delete(foundTodo);

        return new DeleteTodoResponse(true);
    }

    @Override
    public CheckTodosResponse checkTodos() {
        List<Todo> todoList = todoRepository.findAll();
        return new CheckTodosResponse(todoList);
    }

    private Todo findTodo(String id) {
        return todoRepository.findById(id).orElseThrow(
                ()-> new TodoNotFoundException("Todo with id: " + id + " not found") );
    }
}
