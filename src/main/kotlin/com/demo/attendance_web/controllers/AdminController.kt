package com.demo.attendance_web.controllers

import com.demo.attendance_web.entities.Group
import com.demo.attendance_web.entities.Student
import com.demo.attendance_web.entities.Subject
import com.demo.attendance_web.entities.Timeslot
import com.demo.attendance_web.repository.GroupRepository
import com.demo.attendance_web.repository.StudentRepository
import com.demo.attendance_web.repository.SubjectRepository
import com.demo.attendance_web.repository.TeacherRepository
import com.demo.attendance_web.repository.TimeslotRepository
import com.demo.attendance_web.repository.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.security.access.prepost.PreAuthorize
import com.demo.attendance_web.entities.Teacher
import com.demo.attendance_web.entities.User
import com.demo.attendance_web.entities.UserRole
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping


@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ROLE_ADMIN')")

@CrossOrigin(origins = ["*"])
class AdminController(
    private val subjectRepository: SubjectRepository,
    private val groupRepository: GroupRepository,
    private val studentRepository: StudentRepository,
    private val teacherRepository: TeacherRepository,
    private val timeslotRepository: TimeslotRepository,
    private val userRepository: UserRepository
) {
    data class CreateSubjectRequest(val name: String, val teacherId: Long)

    @PostMapping("/subjects")
    fun addSubject(@RequestBody request: CreateSubjectRequest): ResponseEntity<Any> {
        return try {
            val teacher = teacherRepository.findById(request.teacherId).orElse(null)
                ?: return ResponseEntity.badRequest().body("Teacher not found")
            val subject = Subject(name = request.name, teacher = teacher)
            ResponseEntity.ok(subjectRepository.save(subject))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    @PostMapping("/groups")
    fun addGroup(@RequestBody group: Group): ResponseEntity<Any> {
        return try {
            if (groupRepository.existsByName(group.name)) {
                ResponseEntity.badRequest().body("Group already exists")
            } else {
                ResponseEntity.ok(groupRepository.save(group))
            }
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    data class AddStudentRequest(val userId: Long, val groupId: Long)

    @PostMapping("/students")
    fun addStudent(@RequestBody request: AddStudentRequest): ResponseEntity<Any> {
        return try {
            val user = userRepository.findById(request.userId).orElse(null)
                ?: return ResponseEntity.badRequest().body("User not found")
            val group = groupRepository.findById(request.groupId).orElse(null)
                ?: return ResponseEntity.badRequest().body("Group not found")
            val student = Student(user = user, group = group)
            ResponseEntity.ok(studentRepository.save(student))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    @PostMapping("/timeslots")
    fun addTimeslot(@RequestBody timeslot: Timeslot): ResponseEntity<Any> {
        return try {
            ResponseEntity.ok(timeslotRepository.save(timeslot))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    //Update Teacher role
    data class UpdateTeacherRequest(val userId: Long)

    @PostMapping("/teachers")
    fun addTeacher(@RequestBody request: UpdateTeacherRequest): ResponseEntity<Any> {
        return try {
            val user = userRepository.findById(request.userId).orElse(null)
                ?: return ResponseEntity.badRequest().body("User not found")
            // Update user role to TEACHER if not already
            val updatedUser = if (user.roles != UserRole.TEACHER) {
                val newUser = user.copy(roles = UserRole.TEACHER)
                userRepository.save(newUser)
                newUser
            } else {
                user
            }
            val teacher = Teacher(user = updatedUser)
            teacherRepository.save(teacher)
            return ResponseEntity.ok(teacher)
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    data class AssignGroupRequest(val groupId: Long)

    @PutMapping("/students/{studentId}/group")
    fun assignStudentToGroup(
        @PathVariable studentId: Long,
        @RequestBody request: AssignGroupRequest
    ): ResponseEntity<Any> {
        return try {
            val student = studentRepository.findById(studentId).orElse(null)
                ?: return ResponseEntity.badRequest().body("Student not found")
            val group = groupRepository.findById(request.groupId).orElse(null)
                ?: return ResponseEntity.badRequest().body("Group not found")
            val updatedStudent = student.copy(group = group)
            ResponseEntity.ok(studentRepository.save(updatedStudent))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    @GetMapping("/teachers")
    fun listTeachers(): ResponseEntity<List<Teacher>> {
        return try {
            val teachers = teacherRepository.findAll()
            ResponseEntity.ok(teachers)
        } catch (e: Exception) {
            ResponseEntity.badRequest().build()
        }
    }

    @GetMapping("/users")
    fun listUsers(): ResponseEntity<List<User>> {
        return try {
            val users = userRepository.findAll()
            ResponseEntity.ok(users)
        } catch (e: Exception) {
            ResponseEntity.badRequest().build()
        }
    }

    @GetMapping("/groups")
    fun listGroups(): ResponseEntity<List<Group>> {
        return try {
            val groups = groupRepository.findAll()
            ResponseEntity.ok(groups)
        } catch (e: Exception) {
            ResponseEntity.badRequest().build()
        }
    }

    data class CreateUserRequest(
        val name: String,
        val email: String,
        val password: String,
        val groupId: Long
    )

    @PostMapping("/users")
    fun createUserAndAssignStudent(@RequestBody request: CreateUserRequest): ResponseEntity<Any> {
        return try {
            if (userRepository.existsByEmail(request.email)) {
                return ResponseEntity.badRequest().body("User with this email already exists")
            }
            val group = groupRepository.findById(request.groupId).orElse(null)
                ?: return ResponseEntity.badRequest().body("Group not found")
            val user = User(
                name = request.name,
                email = request.email,
                passwordHash = request.password, // In production, hash the password!
                roles = UserRole.STUDENT
            )
            val savedUser = userRepository.save(user)
            // Prevent duplicate student
            if (!studentRepository.existsByUser(savedUser)) {
                val student = Student(user = savedUser, group = group)
                studentRepository.save(student)
            }
            ResponseEntity.ok(savedUser)
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }

    data class UpdateUserActiveRequest(val active: Boolean)

    @PutMapping("/users/{userId}/active")
    fun updateUserActive(
        @PathVariable userId: Long,
        @RequestBody request: UpdateUserActiveRequest
    ): ResponseEntity<Any> {
        return try {
            val user = userRepository.findById(userId).orElse(null)
                ?: return ResponseEntity.badRequest().body("User not found")
            val updatedUser = user.copy(active = request.active)
            userRepository.save(updatedUser)
            ResponseEntity.ok(updatedUser)
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(e.message)
        }
    }
}