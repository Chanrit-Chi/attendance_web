package com.demo.attendance_web.controllers


import com.demo.attendance_web.entities.User
import com.demo.attendance_web.entities.UserRole
import com.demo.attendance_web.repository.UserRepository
import com.demo.attendance_web.security.JwtUtil
import com.demo.attendance_web.service.AuthService
import com.demo.attendance_web.service.CustomUserDetailsService
import com.demo.attendance_web.repository.StudentRepository
import com.demo.attendance_web.entities.Student
import com.demo.attendance_web.repository.TeacherRepository
import com.demo.attendance_web.repository.AdminRepository
import com.demo.attendance_web.entities.Teacher
import com.demo.attendance_web.entities.Admin
import com.demo.attendance_web.repository.GroupRepository
import com.demo.attendance_web.entities.Group
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import kotlin.text.matches

data class AuthRequest(val email: String, val password: String)
data class AuthResponse(val token: String)
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val securityQuestion: String,
    val securityAnswer: String,
    val roles: UserRole,
    val groupId: Long? = null // Only required for students
)
data class PasswordResetRequest(val email: String)
data class PasswordResetWithAnswer(val email: String, val securityAnswer: String, val newPassword: String)

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val jwtUtil: JwtUtil,
    private val userDetailsService: CustomUserDetailsService,
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val authService: AuthService, // Inject AuthService
    private val studentRepository: StudentRepository, // Inject StudentRepository
    private val teacherRepository: TeacherRepository,
    private val adminRepository: AdminRepository,
    private val groupRepository: GroupRepository
) {
    @PostMapping("/login")
    fun login(@RequestBody request: AuthRequest): ResponseEntity<Any> {
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.email, request.password)
        )
        // Only fetch user once
        val user = userRepository.findByEmail(request.email)
            ?: return ResponseEntity.status(401).body("Incorrect email or password")
        val token = jwtUtil.generateToken(user.email)
        val response = mapOf(
            "token" to token,
            "userId" to user.id.toString(),
            "displayName" to user.name
        )
        return ResponseEntity.ok(response)
    }


    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<Any> {
        if (userRepository.findByEmail(request.email) != null) {
            return ResponseEntity.badRequest().body("Email already registered")
        }
        val user = User(
            name = request.name,
            email = request.email,
            passwordHash = passwordEncoder.encode(request.password),
            securityQuestion = request.securityQuestion,
            securityAnswerHash = passwordEncoder.encode(request.securityAnswer),
            roles = request.roles
        )
        userRepository.save(user)
        // Create role-specific entity
        when (user.roles) {
            UserRole.STUDENT -> {
                val group = request.groupId?.let { groupRepository.findById(it).orElse(null) }
                val student = Student(user = user, group = group)
                studentRepository.save(student)
            }
            UserRole.TEACHER -> {
                val teacher = Teacher(user = user)
                teacherRepository.save(teacher)
            }
            UserRole.ADMIN -> {
                val admin = Admin(user = user)
                adminRepository.save(admin)
            }
        }
        val token = jwtUtil.generateToken(user.email)
        val response = mapOf(
            "token" to token,
            "userId" to user.id.toString(),
            "displayName" to user.name
        )
        return ResponseEntity.ok(response)
    }

    //reset password request
    @PostMapping("/security-question")
    fun getSecurityQuestion(@RequestBody request: PasswordResetRequest): Map<String, String> {
        return try {
            val question = authService.requestPasswordReset(request.email)
            mapOf("securityQuestion" to question)
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }
    }


    @PostMapping("/reset-password")
    fun resetPasswordWithAnswer(@RequestBody request: PasswordResetWithAnswer): Map<String, String> {
        return try {
            authService.resetPassword(request.email, request.securityAnswer, request.newPassword)
            mapOf("message" to "Password has been reset successfully")
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }
    }
}
