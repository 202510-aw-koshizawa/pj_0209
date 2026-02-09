package com.example.todo.mapper;

import com.example.todo.model.Todo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TodoMapper {
    int insert(Todo todo);

    List<Todo> findAllOrderByCreatedAtDesc();

    Todo findById(Long id);

    int existsById(Long id);

    int deleteById(Long id);

    int update(Todo todo);

    int toggleCompleted(@Param("id") Long id, @Param("updatedAt") java.time.LocalDateTime updatedAt);
}
