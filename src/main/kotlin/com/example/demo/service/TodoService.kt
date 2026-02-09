package com.example.demo.service

import com.example.demo.dto.TodoCreateRequest
import com.example.demo.dto.TodoResponse
import com.example.demo.dto.TodoUpdateRequest
import com.example.demo.entity.Todo
import com.example.demo.entity.User
import com.example.demo.repository.TodoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TodoService(
    private val todoRepository: TodoRepository
) {

    @Transactional
    fun createTodo(request: TodoCreateRequest, user: User): TodoResponse {
        val todo = Todo(
            title = request.title,
            description = request.description,
            isDone = request.isDone,
            user = user
        )
        val savedTodo = todoRepository.save(todo)
        return TodoResponse.from(savedTodo)
    }

    fun getAllTodos(user: User): List<TodoResponse> {
        return todoRepository.findByUser(user)
            .map { TodoResponse.from(it) }
    }

    fun getTodoById(id: Long, user: User): TodoResponse {
        val todo = todoRepository.findByIdAndUser(id, user)
            ?: throw NoSuchElementException("할 일을 찾을 수 없습니다.")
        return TodoResponse.from(todo)
    }

    @Transactional
    fun updateTodo(id: Long, request: TodoUpdateRequest, user: User): TodoResponse {
        val todo = todoRepository.findByIdAndUser(id, user)
            ?: throw NoSuchElementException("할 일을 찾을 수 없습니다.")

        request.title?.let { todo.title = it }
        request.description?.let { todo.description = it }
        request.isDone?.let { todo.isDone = it }

        return TodoResponse.from(todo)
    }

    @Transactional
    fun deleteTodo(id: Long, user: User) {
        val todo = todoRepository.findByIdAndUser(id, user)
            ?: throw NoSuchElementException("할 일을 찾을 수 없습니다.")
        todoRepository.delete(todo)
    }
}
