package com.demo.attendance_web.controllers

import com.demo.attendance_web.entities.User
import com.demo.attendance_web.repository.UserRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.security.crypto.password.PasswordEncoder

// Data class for login request
data class LoginRequest(val email: String, val password: String)

@RestController
@RequestMapping("/api/users")
class UserController {

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginRequest): ResponseEntity<Any> {
        val user = userRepository.findByEmail(loginRequest.email)
        return if (user != null && passwordEncoder.matches(loginRequest.password, user.password)) {
            ResponseEntity.ok(user)
        } else {
            ResponseEntity.status(401).body("Invalid credentials")
        }
    }

    @GetMapping
    fun listUsers(): List<User> {
        return userRepository.findAll()
    }

    //Get Active User
    @GetMapping("/active")

    fun getActiveUsers(): List<User> {
        return userRepository.findByActiveTrue()
    }

    // current user profile
    @GetMapping("/me")
    fun me(principal: java.security.Principal?): ResponseEntity<User> {
        if (principal == null) return ResponseEntity.status(401).build()
        val email = principal.name
        val user = userRepository.findByEmail(email)
        return if (user != null) ResponseEntity.ok(user) else ResponseEntity.notFound().build()
    }

    @GetMapping("/{id:\\d+}")
    fun getUser(@PathVariable id: Long): ResponseEntity<User> {
        val user = userRepository.findById(id)
        return if (user.isPresent) {
            ResponseEntity.ok(user.get())
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PostMapping
    fun createUser(@RequestBody user: User): User {
        return userRepository.save(user)
    }

    @PutMapping("/{id:\\d+}")
    fun updateUser(@PathVariable id: Long, @RequestBody user: User): ResponseEntity<User> {
        val existingUser = userRepository.findById(id)
        return if (existingUser.isPresent) {
            val updatedUser = existingUser.get().copy(
                name = user.name,
                email = user.email,
                passwordHash = user.passwordHash,
                roles = user.roles
            )
            ResponseEntity.ok(userRepository.save(updatedUser))
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @DeleteMapping("/{id:\\d+}")
    fun deleteUser(@PathVariable id: Long): ResponseEntity<Void> {
        return if (userRepository.existsById(id)) {
            userRepository.deleteById(id)
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}