package com.example.demo.controller

import com.example.demo.dto.TodoCreateRequest
import com.example.demo.dto.TodoUpdateRequest
import com.example.demo.service.TodoService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
@RequestMapping("/todos")
class TodoViewController(
    private val todoService: TodoService
) {

    @GetMapping
    fun list(model: Model): String {
        val todos = todoService.getAllTodos()
        model.addAttribute("todos", todos)
        return "todos/list"
    }

    @GetMapping("/create")
    fun createForm(): String {
        return "todos/create"
    }

    @PostMapping("/create")
    fun create(@ModelAttribute request: TodoCreateRequest): String {
        todoService.createTodo(request)
        return "redirect:/todos"
    }

    @GetMapping("/{id}/edit")
    fun editForm(@PathVariable id: Long, model: Model): String {
        val todo = todoService.getTodoById(id)
        model.addAttribute("todo", todo)
        return "todos/edit"
    }

    @PostMapping("/{id}/edit")
    fun edit(
        @PathVariable id: Long,
        @RequestParam title: String,
        @RequestParam(required = false) description: String?
    ): String {
        todoService.updateTodo(id, TodoUpdateRequest(
            title = title,
            description = description,
            isDone = null
        ))
        return "redirect:/todos"
    }

    @PostMapping("/{id}/toggle")
    fun toggleDone(@PathVariable id: Long): String {
        val todo = todoService.getTodoById(id)
        todoService.updateTodo(id, TodoUpdateRequest(
            title = null,
            description = null,
            isDone = !todo.isDone
        ))
        return "redirect:/todos"
    }

    @PostMapping("/{id}/delete")
    fun delete(@PathVariable id: Long): String {
        todoService.deleteTodo(id)
        return "redirect:/todos"
    }
}
