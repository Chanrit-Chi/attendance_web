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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder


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

    data class SubjectResponse(val id: Long, val name: String, val teacherId: Long, val teacherUserId: Long)

    @PostMapping("/subjects")
    fun addSubject(@RequestBody request: CreateSubjectRequest): ResponseEntity<Any> {
        return try {
            // Try to find an existing Teacher first
            var teacher = teacherRepository.findById(request.teacherId).orElse(null)

            // If not found as Teacher, try to interpret teacherId as a User id and create Teacher record if possible
            if (teacher == null) {
                val user = userRepository.findById(request.teacherId).orElse(null)
                if (user != null) {
                    // promote user to teacher role if needed
                    val updatedUser = if (user.roles != UserRole.TEACHER) {
                        val newUser = user.copy(roles = UserRole.TEACHER)
                        userRepository.save(newUser)
                        newUser
                    } else user

                    teacher = teacherRepository.save(Teacher(user = updatedUser))
                }
            }

            if (teacher == null) {
                return ResponseEntity.badRequest().body("Teacher not found")
            }

            val subject = Subject(name = request.name, teacher = teacher)
            val saved = subjectRepository.save(subject)
            // Return compact response to avoid serializing full entity graphs
            val resp = SubjectResponse(id = saved.id, name = saved.name, teacherId = teacher.id, teacherUserId = teacher.user.id!!)
            ResponseEntity.ok(resp)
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

    data class TimeslotInput(
        val groupId: Long,
        val subjectId: Long,
        val date: String, // ISO format: yyyy-MM-dd
        val session: Int,
        val room: String
    )

    data class TimeslotResponse(val id: Long, val groupId: Long, val subjectId: Long, val date: String, val session: Int, val room: String, val startTime: String, val endTime: String)

    @PostMapping("/timeslots")
    fun addTimeslot(@RequestBody input: TimeslotInput): ResponseEntity<Any> {
        return try {
            val group = groupRepository.findById(input.groupId).orElse(null)
                ?: return ResponseEntity.badRequest().body("Group not found")
            val subject = subjectRepository.findById(input.subjectId).orElse(null)
                ?: return ResponseEntity.badRequest().body("Subject not found")
            val date = java.time.LocalDate.parse(input.date)
            val sessionEnum = Session.fromIndex(input.session)
                ?: return ResponseEntity.badRequest().body("Invalid session index")
            val startTime = java.time.LocalTime.parse(sessionEnum.startTime)
            val endTime = java.time.LocalTime.parse(sessionEnum.endTime)
            val timeslot = Timeslot(
                group = group,
                subject = subject,
                date = date,
                session = input.session,
                room = input.room,
                startTime = startTime,
                endTime = endTime
            )
            val saved = timeslotRepository.save(timeslot)
            val resp = TimeslotResponse(
                id = saved.id,
                groupId = group.id,
                subjectId = subject.id,
                date = saved.date.toString(),
                session = saved.session,
                room = saved.room,
                startTime = saved.startTime.toString(),
                endTime = saved.endTime.toString()
            )
            ResponseEntity.ok(resp)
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

    // New: assign student to group by userId (convenience endpoint for callers that have userId)
    data class AssignStudentByUserRequest(val userId: Long, val groupId: Long)

    @PostMapping("/students/assign")
    fun assignStudentByUser(@RequestBody request: AssignStudentByUserRequest): ResponseEntity<Any> {
        return try {
            val user = userRepository.findById(request.userId).orElse(null)
                ?: return ResponseEntity.badRequest().body("User not found")
            val group = groupRepository.findById(request.groupId).orElse(null)
                ?: return ResponseEntity.badRequest().body("Group not found")

            // Use repository method to find student by user id
            val existingStudent = studentRepository.findByUserId(user.id!!)

            return if (existingStudent == null) {
                val student = Student(user = user, group = group)
                ResponseEntity.ok(studentRepository.save(student))
            } else {
                val updatedStudent = existingStudent.copy(group = group)
                ResponseEntity.ok(studentRepository.save(updatedStudent))
            }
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

    @GetMapping("/users/active")
    fun getActiveUsers(): ResponseEntity<List<User>> {
        return try {
            val users = userRepository.findByActiveTrue()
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

            // Hash the password before saving
            val encoder = BCryptPasswordEncoder()
            val hashed = encoder.encode(request.password)

            val user = User(
                name = request.name,
                email = request.email,
                passwordHash = hashed,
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

    enum class Session(val index: Int, val startTime: String, val endTime: String) {
        SESSION_0(0, "08:30", "09:50"),
        SESSION_1(1, "10:00", "11:20"),
        SESSION_2(2, "11:30", "12:50"),
        SESSION_3(3, "13:00", "14:20"),
        SESSION_4(4, "14:30", "15:50"),
        SESSION_5(5, "16:00", "17:20"),
        SESSION_6(6, "17:30", "18:50"),
        SESSION_7(7, "19:00", "20:20"),
        SESSION_8(8, "20:30", "21:50"),
        SESSION_9(9, "22:00", "23:20");
        companion object {
            fun fromIndex(index: Int): Session? = values().find { it.index == index }
        }
    }
}