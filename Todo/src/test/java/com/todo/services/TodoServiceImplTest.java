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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TodoServiceImplTest {
    private CreateTodoRequest request;
    private CreateTodoResponse response;

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private TodoService todoService;

    @BeforeEach
    void setUp() {
        todoRepository.deleteAll();
        request = new CreateTodoRequest("Dishes","Wash the dishes at 5pm");
        response = todoService.createTodo(request);
    }

    @Test
    void createTodo_returnsTodo() {
        Todo savedTodo = todoRepository.findById(response.id()).orElseThrow();

        assertNotNull(response.id());
        assertEquals(request.title(), savedTodo.getTitle());
        assertEquals(request.description(), savedTodo.getDescription());
        assertNotNull(savedTodo.getCreatedAt());
        assertNotNull(savedTodo.getUpdatedAt());
    }

    @Test
    void updateTodo_updatesSavedTodo() {
        Todo savedTodo = todoRepository.findById(response.id()).orElseThrow();
        savedTodo.setUpdatedAt(new Date(0));
        todoRepository.save(savedTodo);
        UpdateTodoRequest updateRequest = new UpdateTodoRequest(response.id(),"Bank","Go to the bank at 10am");
        UpdateTodoResponse updateResponse = todoService.updateTodo(updateRequest);
        Todo updatedTodo = todoRepository.findById(response.id()).orElseThrow();

        assertEquals(response.id(),updateResponse.id());
        assertTrue(updateResponse.status());
        assertEquals(updateRequest.title(), updatedTodo.getTitle());
        assertEquals(updateRequest.description(), updatedTodo.getDescription());
        assertTrue(updatedTodo.getUpdatedAt().after(new Date(0)));
    }

    @Test
    void deleteTodo_deletesSavedTodo() {

        DeleteTodoRequest deleteRequest = new DeleteTodoRequest(response.id());
        DeleteTodoResponse deleteResponse = todoService.deleteTodo(deleteRequest);

        assertTrue(deleteResponse.status());
        assertTrue(todoRepository.findAll().isEmpty());
    }

    @Test
    void checkTodos_returnsAllSavedTodos() {
        CreateTodoResponse secondResponse = todoService.createTodo(
                new CreateTodoRequest("Bank", "Go to the bank at 10am"));

        CheckTodosResponse checkTodosResponse = todoService.checkTodos();

        assertEquals(2, checkTodosResponse.todos().size());
        assertTrue(checkTodosResponse.todos().stream()
                .anyMatch(todo -> response.id().equals(todo.getId())));
        assertTrue(checkTodosResponse.todos().stream()
                .anyMatch(todo -> secondResponse.id().equals(todo.getId())));
    }

    @Test
    void checkTodos_returnsEmptyListWhenNoTodosExist() {
        todoRepository.deleteAll();

        CheckTodosResponse checkTodosResponse = todoService.checkTodos();

        assertNotNull(checkTodosResponse);
        assertTrue(checkTodosResponse.todos().isEmpty());
    }

    @Test
    void updateTodo_throwsWhenTodoDoesNotExist() {
        UpdateTodoRequest updateRequest = new UpdateTodoRequest("missing", "Bank", "Go to the bank");

        TodoNotFoundException exception = assertThrows(TodoNotFoundException.class,
                () -> todoService.updateTodo(updateRequest));

        assertEquals("Todo with id: missing not found", exception.getMessage());
    }

    @Test
    void deleteTodo_throwsWhenTodoDoesNotExist() {
        DeleteTodoRequest deleteRequest = new DeleteTodoRequest("missing");

        TodoNotFoundException exception = assertThrows(TodoNotFoundException.class,
                () -> todoService.deleteTodo(deleteRequest));

        assertEquals("Todo with id: missing not found", exception.getMessage());
    }
}