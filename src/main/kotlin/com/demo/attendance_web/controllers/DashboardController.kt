package com.demo.attendance_web.controllers

import com.demo.attendance_web.entities.Attendance
import com.demo.attendance_web.entities.Timeslot
import com.demo.attendance_web.repository.AttendanceRepository
import com.demo.attendance_web.repository.GroupRepository
import com.demo.attendance_web.repository.StudentRepository
import com.demo.attendance_web.repository.SubjectRepository
import com.demo.attendance_web.repository.TimeslotRepository
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.time.LocalTime
import org.springframework.security.core.context.SecurityContextHolder


@RestController
@RequestMapping("/dashboard")
@PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
@CrossOrigin(origins = ["*"])
class DashboardController
    (
        private val groupRepository: GroupRepository,
        private val subjectRepository: SubjectRepository,
        private val timeslotRepository: TimeslotRepository,
        private val studentRepository: StudentRepository,
        private val attendanceRepository: AttendanceRepository) {

    @GetMapping("/groups")
    fun getAllGroups() = groupRepository.findAll()

    @GetMapping("/subjects")
    fun getAllSubjects() = subjectRepository.findAll()

    @GetMapping("/timeslots")
    fun getAllTimeslots(@RequestParam groupId: Long, @RequestParam date: String): List<Timeslot> {
        val group = groupRepository.findById(groupId).orElseThrow { Exception("Group not found") }
        return timeslotRepository.findByGroupAndDate(group, LocalDate.parse(date))
    }

    // return students for a group as DTOs (omit sensitive fields like passwordHash)
    data class StudentDto(
        val id: Long,
        val userId: Long?,
        val name: String,
        val email: String,
        val avatar: String?,
        val imageUrl: String?,
        val groupId: Long?
    )

    @GetMapping("/groups/{groupId}/students")
    fun getStudentsByGroup(@PathVariable groupId: Long): List<StudentDto> {
        val group = groupRepository.findById(groupId).orElseThrow { Exception("Group not found") }
        val students = studentRepository.findByGroup(group)
        return students.map { s ->
            val u = s.user
            StudentDto(
                id = s.id,
                userId = u.id,
                name = u.name,
                email = u.email,
                avatar = u.avatar,
                imageUrl = u.imageUrl,
                groupId = s.group?.id
            )
        }
    }

    // Combined DTOs for timeslot attendance
    data class StudentAttendanceDto(
        val studentId: Long,
        val name: String,
        val email: String,
        val avatar: String?,
        val imageUrl: String?,
        val attendanceId: Long?,
        val status: Attendance.AttendanceStatus?
    )

    data class TimeslotAttendanceDto(
        val timeslotId: Long,
        val session: Int,
        val room: String?,
        val students: List<StudentAttendanceDto>
    )

    /**
     * GET /dashboard/sessions/attendance?groupId=&date=&session=
     * Returns a list of timeslot attendance entries (typically one timeslot per session)
     */
    @GetMapping("/sessions/attendance")
    fun getSessionAttendance(@RequestParam groupId: Long, @RequestParam date: String, @RequestParam session: Int): Any {
        return try {
            val group = groupRepository.findById(groupId).orElseThrow { Exception("Group not found") }
            val dateLd = LocalDate.parse(date)
            val timeslots = timeslotRepository.findByGroupAndDateAndSession(group, dateLd, session)

            // Fetch students once
            val students = studentRepository.findByGroup(group)

            val result = timeslots.map { ts ->
                val records = attendanceRepository.findByTimeslotAndAttendanceDate(ts, dateLd)
                val recordMap = records.associateBy { it.student.id }

                val studentDtos = students.map { s ->
                    val u = s.user
                    val rec = recordMap[s.id]
                    StudentAttendanceDto(
                        studentId = s.id,
                        name = u.name,
                        email = u.email,
                        avatar = u.avatar,
                        imageUrl = u.imageUrl,
                        attendanceId = rec?.id,
                        status = rec?.status
                    )
                }

                TimeslotAttendanceDto(
                    timeslotId = ts.id,
                    session = ts.session,
                    room = ts.room,
                    students = studentDtos
                )
            }

            mapOf("date" to dateLd.toString(), "session" to session, "timeslots" to result)
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }
    }

    //returns session index and computed start/end times
    data class SessionDto(
        val index: Int,
        val startTime: String,
        val endTime: String,
        val label: String
    )

    @GetMapping("/sessions")
    fun getSessions(): List<SessionDto> {
        // Assumptions: sessions are indexed 0..9, session duration = 80 minutes, break = 10 minutes
        val sessionCount = 10
        val sessionDurationMinutes = 80L
        val breakMinutes = 10L
        val cycleMinutes = sessionDurationMinutes + breakMinutes
        val firstStart = LocalTime.of(8, 30)

        return (0 until sessionCount).map { idx ->
            val start = firstStart.plusMinutes(idx * cycleMinutes)
            val end = start.plusMinutes(sessionDurationMinutes)
            val s = start.toString()
            val e = end.toString()
            SessionDto(index = idx, startTime = s, endTime = e, label = "$s - $e")
        }
    }

    @GetMapping("/whoami")
    fun whoami(): Map<String, Any?> {
        val auth = SecurityContextHolder.getContext().authentication
        return mapOf(
            "authenticated" to (auth != null && auth.isAuthenticated),
            "principal" to auth?.principal,
            "authorities" to auth?.authorities?.map { it.authority }
        )
    }
}