package com.demo.attendance_web.controllers


import com.demo.attendance_web.repository.AttendanceRepository
import com.demo.attendance_web.repository.StudentRepository
import com.demo.attendance_web.repository.TimeslotRepository
import com.demo.attendance_web.service.AttendanceService
import com.demo.attendance_web.entities.Attendance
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


@RestController
@RequestMapping("/api/attendance")
class AttendanceController {

    @Autowired
    private lateinit var attendanceService: AttendanceService

    @PostMapping("/mark")
    @PreAuthorize("hasRole('ROLE_TEACHER')")
    fun markAttendance(@RequestBody request: MarkAttendanceRequest): Any {
        return try {
            val attendance = attendanceService.markAttendance(request)
            mapOf("message" to "Attendance marked successfully", "attendanceId" to attendance.id)
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }
    }

    @PostMapping("/update")
    @PreAuthorize("hasRole('ROLE_TEACHER')")
    fun updateAttendance(@RequestParam attendanceId: Long, @RequestParam status: Attendance.AttendanceStatus): Any {
        return try {
            val attendance = attendanceService.updateAttendance(attendanceId, status)
            mapOf("message" to "Attendance updated successfully", "attendanceId" to attendance.id)
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Unknown error"))
        }

    }
}