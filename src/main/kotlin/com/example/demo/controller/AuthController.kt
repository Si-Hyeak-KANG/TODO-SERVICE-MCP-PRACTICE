package com.example.demo.controller

import com.example.demo.dto.LoginRequest
import com.example.demo.dto.SignupRequest
import com.example.demo.service.UserService
import jakarta.servlet.http.HttpSession
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
class AuthController(
    private val userService: UserService
) {

    @GetMapping("/")
    fun root(session: HttpSession): String {
        val userId = session.getAttribute("userId") as? Long
        return if (userId != null) {
            "redirect:/todos"
        } else {
            "redirect:/login"
        }
    }

    @GetMapping("/signup")
    fun signupForm(): String {
        return "auth/signup"
    }

    @PostMapping("/signup")
    fun signup(@ModelAttribute request: SignupRequest, model: Model): String {
        return try {
            userService.signup(request)
            "redirect:/login?signup=success"
        } catch (e: IllegalArgumentException) {
            model.addAttribute("error", e.message)
            "auth/signup"
        }
    }

    @GetMapping("/login")
    fun loginForm(
        @RequestParam(required = false) signup: String?,
        @RequestParam(required = false) error: String?,
        model: Model
    ): String {
        if (signup == "success") {
            model.addAttribute("message", "회원가입이 완료되었습니다. 로그인해주세요.")
        }
        if (error != null) {
            model.addAttribute("error", "로그인에 실패했습니다.")
        }
        return "auth/login"
    }

    @PostMapping("/login")
    fun login(
        @ModelAttribute request: LoginRequest,
        session: HttpSession,
        model: Model
    ): String {
        return try {
            val user = userService.login(request.email, request.password)
            session.setAttribute("userId", user.id)
            session.setAttribute("userNickname", user.nickname)
            "redirect:/todos"
        } catch (e: IllegalArgumentException) {
            model.addAttribute("error", e.message)
            "auth/login"
        }
    }

    @GetMapping("/logout")
    fun logout(session: HttpSession): String {
        session.invalidate()
        return "redirect:/login"
    }
}
