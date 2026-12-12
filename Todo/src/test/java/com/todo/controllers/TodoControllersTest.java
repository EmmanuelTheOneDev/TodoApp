package com.todo.controllers;

import com.todo.data.models.Todo;
import com.todo.dtos.requests.CreateTodoRequest;
import com.todo.dtos.requests.DeleteTodoRequest;
import com.todo.dtos.requests.UpdateTodoRequest;
import com.todo.dtos.responses.CheckTodosResponse;
import com.todo.dtos.responses.CreateTodoResponse;
import com.todo.dtos.responses.DeleteTodoResponse;
import com.todo.dtos.responses.UpdateTodoResponse;
import com.todo.exceptions.GlobalExceptionHandler;
import com.todo.exceptions.TodoNotFoundException;
import com.todo.services.TodoService;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TodoControllersTest {
    private MockMvc mockMvc;
    private TodoService todoService;

    @BeforeEach
    void setUp() {
        todoService = mock(TodoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new TodoControllers(todoService))
                .setControllerAdvice(GlobalExceptionHandler.class)
                .build();
    }

    @Test
    @SneakyThrows
    void checkTodos_returnsTodos() {
        Todo todo = new Todo();
        todo.setId("todo-1");
        todo.setTitle("Dishes");
        todo.setDescription("Wash the dishes");
        CheckTodosResponse response = new CheckTodosResponse(List.of(todo));
        when(todoService.checkTodos()).thenReturn(response);

        mockMvc.perform(get("/Todo/check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data.todos[0].id").value("todo-1"))
                .andExpect(jsonPath("$.data.todos[0].title").value("Dishes"))
                .andExpect(jsonPath("$.data.todos[0].description").value("Wash the dishes"));

        verify(todoService).checkTodos();
    }

    @Test
    @SneakyThrows
    void createTodo_returnsCreated() {
        CreateTodoRequest request = new CreateTodoRequest("Dishes", "Wash the dishes");
        when(todoService.createTodo(request)).thenReturn(new CreateTodoResponse("todo-1"));

        mockMvc.perform(post("/Todo/new")
                        .param("title", "Dishes")
                        .param("description", "Wash the dishes"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data.id").value("todo-1"));

        verify(todoService).createTodo(request);
    }

    @Test
    @SneakyThrows
    void updateTodo_returnsUpdatedTodo(){
        UpdateTodoRequest request = new UpdateTodoRequest("todo-1", "Bank", "Visit the bank");
        when(todoService.updateTodo(request)).thenReturn(new UpdateTodoResponse("todo-1", true));

        mockMvc.perform(post("/Todo/update")
                        .param("id", "todo-1")
                        .param("title", "Bank")
                        .param("description", "Visit the bank"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data.id").value("todo-1"))
                .andExpect(jsonPath("$.data.status").value(true));

        verify(todoService).updateTodo(request);
    }

    @Test
    @SneakyThrows
    void updateTodo_returnsNotFoundWhenTodoDoesNotExist() {
        UpdateTodoRequest request = new UpdateTodoRequest("missing", "Bank", "Visit the bank");
        doThrow(new TodoNotFoundException("Todo with id: missing not found"))
                .when(todoService).updateTodo(request);

        mockMvc.perform(post("/Todo/update")
                        .param("id", "missing")
                        .param("title", "Bank")
                        .param("description", "Visit the bank"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(false))
                .andExpect(jsonPath("$.data").value("Todo with id: missing not found"));

        verify(todoService).updateTodo(request);
    }

    @Test
    @SneakyThrows
    void deleteTodo_returnsDeletedTodo() {
        DeleteTodoRequest request = new DeleteTodoRequest("todo-1");
        when(todoService.deleteTodo(request)).thenReturn(new DeleteTodoResponse(true));

        mockMvc.perform(post("/Todo/delete").param("id", "todo-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data.status").value(true));

        verify(todoService).deleteTodo(request);
    }

    @Test
    void deleteTodo_returnsNotFoundWhenTodoDoesNotExist() throws Exception {
        DeleteTodoRequest request = new DeleteTodoRequest("missing");
        doThrow(new TodoNotFoundException("Todo with id: missing not found"))
                .when(todoService).deleteTodo(request);

        mockMvc.perform(post("/Todo/delete").param("id", "missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(false))
                .andExpect(jsonPath("$.data").value("Todo with id: missing not found"));

        verify(todoService).deleteTodo(request);
    }
}