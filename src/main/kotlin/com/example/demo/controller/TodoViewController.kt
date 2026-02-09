package com.example.demo.controller

import com.example.demo.dto.TodoCreateRequest
import com.example.demo.dto.TodoUpdateRequest
import com.example.demo.service.TodoService
import com.example.demo.service.UserService
import jakarta.servlet.http.HttpSession
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
@RequestMapping("/todos")
class TodoViewController(
    private val todoService: TodoService,
    private val userService: UserService
) {

    @GetMapping
    fun list(session: HttpSession, model: Model): String {
        val userId = session.getAttribute("userId") as? Long
            ?: return "redirect:/login"

        val user = userService.findById(userId)
        val todos = todoService.getAllTodos(user)
        
        model.addAttribute("todos", todos)
        model.addAttribute("userNickname", session.getAttribute("userNickname"))
        return "todos/list"
    }

    @GetMapping("/create")
    fun createForm(session: HttpSession): String {
        val userId = session.getAttribute("userId") as? Long
            ?: return "redirect:/login"
        return "todos/create"
    }

    @PostMapping("/create")
    fun create(
        @ModelAttribute request: TodoCreateRequest,
        session: HttpSession
    ): String {
        val userId = session.getAttribute("userId") as? Long
            ?: return "redirect:/login"

        val user = userService.findById(userId)
        todoService.createTodo(request, user)
        return "redirect:/todos"
    }

    @GetMapping("/{id}/edit")
    fun editForm(
        @PathVariable id: Long,
        session: HttpSession,
        model: Model
    ): String {
        val userId = session.getAttribute("userId") as? Long
            ?: return "redirect:/login"

        val user = userService.findById(userId)
        val todo = todoService.getTodoById(id, user)
        model.addAttribute("todo", todo)
        return "todos/edit"
    }

    @PostMapping("/{id}/edit")
    fun edit(
        @PathVariable id: Long,
        @RequestParam title: String,
        @RequestParam(required = false) description: String?,
        session: HttpSession
    ): String {
        val userId = session.getAttribute("userId") as? Long
            ?: return "redirect:/login"

        val user = userService.findById(userId)
        todoService.updateTodo(id, TodoUpdateRequest(
            title = title,
            description = description,
            isDone = null
        ), user)
        return "redirect:/todos"
    }

    @PostMapping("/{id}/toggle")
    fun toggleDone(
        @PathVariable id: Long,
        session: HttpSession
    ): String {
        val userId = session.getAttribute("userId") as? Long
            ?: return "redirect:/login"

        val user = userService.findById(userId)
        val todo = todoService.getTodoById(id, user)
        todoService.updateTodo(id, TodoUpdateRequest(
            title = null,
            description = null,
            isDone = !todo.isDone
        ), user)
        return "redirect:/todos"
    }

    @PostMapping("/{id}/delete")
    fun delete(
        @PathVariable id: Long,
        session: HttpSession
    ): String {
        val userId = session.getAttribute("userId") as? Long
            ?: return "redirect:/login"

        val user = userService.findById(userId)
        todoService.deleteTodo(id, user)
        return "redirect:/todos"
    }
}
