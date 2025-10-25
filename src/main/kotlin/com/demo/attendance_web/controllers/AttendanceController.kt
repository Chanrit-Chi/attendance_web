package com.demo.attendance_web.controllers


import com.demo.attendance_web.entities.Attendance
import com.demo.attendance_web.repository.AttendanceRepository
import com.demo.attendance_web.repository.StudentRepository
import com.demo.attendance_web.repository.TimeslotRepository
import com.demo.attendance_web.service.AttendanceService
import com.demo.attendance_web.service.MarkAttendanceByStudentRequest
import com.demo.attendance_web.service.MarkAttendanceRequest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate


@RestController
@RequestMapping("/api/attendance")
@PreAuthorize("hasRole('ROLE_TEACHER')")
class AttendanceController {

    @Autowired
    private lateinit var attendanceService: AttendanceService

    @Autowired
    private lateinit var attendanceRepository: AttendanceRepository

    @Autowired
    private lateinit var timeslotRepository: TimeslotRepository

    data class AttendanceDto(
        val attendanceId: Long?,
        val studentId: Long,
        val status: Attendance.AttendanceStatus?
    )

    @GetMapping("/records")
    fun getAttendanceRecords(@RequestParam timeslotId: Long, @RequestParam date: String): Any {
        return try {
            val timeslot = timeslotRepository.findById(timeslotId)
                .orElseThrow { IllegalArgumentException("Timeslot with id $timeslotId not found") }
            val records = attendanceRepository.findByTimeslotAndAttendanceDate(timeslot, LocalDate.parse(date))
            records.map { r -> AttendanceDto(attendanceId = r.id, studentId = r.student.id, status = r.status) }
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }
    }

    @PostMapping("/mark")
    fun markAttendance(@RequestBody request: MarkAttendanceRequest): Any {
        return try {
            val attendance = attendanceService.markAttendance(request)
            mapOf("message" to "Attendance marked successfully", "attendanceId" to attendance.id)
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }
    }

    @PostMapping("/markByStudent")
    fun markAttendanceByStudent(@RequestBody request: MarkAttendanceByStudentRequest): Any {
        return try {
            val attendance = attendanceService.markAttendanceByStudent(request)
            mapOf("message" to "Attendance marked successfully", "attendanceId" to attendance.id)
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }
    }

    @PostMapping("/update")
    fun updateAttendance(@RequestParam attendanceId: Long, @RequestParam status: Attendance.AttendanceStatus): Any {
        return try {
            val attendance = attendanceService.updateAttendance(attendanceId, status)
            mapOf("message" to "Attendance updated successfully", "attendanceId" to attendance.id)
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }

    }
}