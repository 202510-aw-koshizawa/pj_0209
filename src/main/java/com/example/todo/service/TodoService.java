package com.example.todo.service;

import com.example.todo.mapper.TodoMapper;
import com.example.todo.model.Todo;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoMapper todoMapper;

    @Transactional
    public void create(String title, String description, Integer priority) {
        Todo todo = new Todo(
                null,
                title,
                description,
                priority,
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        todoMapper.insert(todo);
    }

    @Transactional(readOnly = true)
    public List<Todo> findAllOrderByCreatedAtDesc() {
        return todoMapper.findAllOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Todo findById(Long id) {
        Todo todo = todoMapper.findById(id);
        if (todo == null) {
            throw new IllegalArgumentException("ToDoが見つかりません: " + id);
        }
        return todo;
    }

    @Transactional
    public void update(Long id, String title, String description, Integer priority, Boolean completed) {
        if (todoMapper.existsById(id) == 0) {
            throw new IllegalArgumentException("ToDoが見つかりません: " + id);
        }
        Todo todo = new Todo(
                id,
                title,
                description,
                priority,
                completed,
                null,
                LocalDateTime.now()
        );
        todoMapper.update(todo);
    }

    @Transactional
    public void toggleCompleted(Long id) {
        if (todoMapper.existsById(id) == 0) {
            throw new IllegalArgumentException("ToDoが見つかりません: " + id);
        }
        todoMapper.toggleCompleted(id, LocalDateTime.now());
    }

    @Transactional
    public void delete(Long id) {
        if (todoMapper.existsById(id) == 0) {
            throw new IllegalArgumentException("指定されたToDoが見つかりません: " + id);
        }
        todoMapper.deleteById(id);
    }
}
