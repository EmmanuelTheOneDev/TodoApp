package com.todo.data.models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document
public class Todo {
    @Id
    private String id;
    private String title;
    private String description;
    private Date createdAt;
    private Date updatedAt;
}
