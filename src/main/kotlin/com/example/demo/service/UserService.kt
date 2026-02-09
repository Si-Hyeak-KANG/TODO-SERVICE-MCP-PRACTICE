package com.example.demo.service

import com.example.demo.dto.SignupRequest
import com.example.demo.dto.UserResponse
import com.example.demo.entity.User
import com.example.demo.repository.UserRepository
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: BCryptPasswordEncoder
) {

    @Transactional
    fun signup(request: SignupRequest): UserResponse {
        val email = requireNotNull(request.email) { "이메일을 입력해주세요." }
        val password = requireNotNull(request.password) { "비밀번호를 입력해주세요." }
        val nickname = requireNotNull(request.nickname) { "닉네임을 입력해주세요." }

        if (userRepository.existsByEmail(email)) {
            throw IllegalArgumentException("이미 사용 중인 이메일입니다.")
        }

        val user = User(
            email = email,
            password = passwordEncoder.encode(password),
            nickname = nickname
        )

        val savedUser = userRepository.save(user)
        return UserResponse.from(savedUser)
    }

    fun login(email: String?, password: String?): User {
        if (email.isNullOrBlank() || password.isNullOrBlank()) {
            throw IllegalArgumentException("이메일과 비밀번호를 입력해주세요.")
        }

        val user = userRepository.findByEmail(email)
            ?: throw IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.")

        if (!passwordEncoder.matches(password, user.password)) {
            throw IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.")
        }

        return user
    }

    fun findById(id: Long): User {
        return userRepository.findById(id).orElseThrow {
            throw NoSuchElementException("사용자를 찾을 수 없습니다.")
        }
    }
}
