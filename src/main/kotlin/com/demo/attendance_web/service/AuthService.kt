package com.demo.attendance_web.service

import com.demo.attendance_web.repository.UserRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class AuthService (
    private var userRepository: UserRepository,
    private var passwordEncoder: PasswordEncoder,
) {
    fun requestPasswordReset(email: String): String {
        val user = userRepository.findByEmail(email)
            ?: throw RuntimeException("Email not found")
        val securityQuestion = user.securityQuestion
        if (securityQuestion.isNullOrEmpty()) {
            throw RuntimeException("Security question not set for this user")
        }
        return securityQuestion
    }

    fun verifySecurityAnswer(email: String, answer: String): Boolean {
        val user = userRepository.findByEmail(email)
            ?: throw RuntimeException("Email not found")
        val answerHash = user.securityAnswerHash
            ?: throw RuntimeException("Security answer not set for this user")
        return passwordEncoder.matches(answer, answerHash)
    }

    fun resetPassword(email: String, answer: String, newPassword: String) {
        val user = userRepository.findByEmail(email)
            ?: throw RuntimeException("Invalid email")
        val answerHash = user.securityAnswerHash
            ?: throw RuntimeException("Security answer not set for this user")
        if (!passwordEncoder.matches(answer, answerHash)) {
            throw RuntimeException("Incorrect security answer")
        }
        user.passwordHash = passwordEncoder.encode(newPassword)
        userRepository.save(user)
    }
}