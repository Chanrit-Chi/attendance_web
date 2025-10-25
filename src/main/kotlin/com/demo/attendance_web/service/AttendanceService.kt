package com.demo.attendance_web.service


import com.demo.attendance_web.entities.Attendance
import com.demo.attendance_web.repository.AttendanceRepository
import com.demo.attendance_web.repository.StudentRepository
import com.demo.attendance_web.repository.TimeslotRepository
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.stereotype.Service

data class MarkAttendanceRequest(
    val email: String,
    val timeslotId: Long,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    val attendanceDate: java.time.LocalDate,
    val status: Attendance.AttendanceStatus
)


data class MarkAttendanceByStudentRequest(
    val studentId: Long,
    val timeslotId: Long,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    val attendanceDate: java.time.LocalDate,
    val status: Attendance.AttendanceStatus
)


@Service
class AttendanceService(
    private val attendanceRepository: AttendanceRepository,
    private val timeslotRepository: TimeslotRepository,
    private val studentRepository: StudentRepository
) {
    fun markAttendance(request: MarkAttendanceRequest): Attendance {
        val (email, timeslotId, attendanceDate, status) = request
        val student = studentRepository.findByUserEmail(email)
            ?: throw IllegalArgumentException("Student with email $email not found")
        val timeslot = timeslotRepository.findById(timeslotId)
            .orElseThrow { IllegalArgumentException("Timeslot with id $timeslotId not found") }

        // Check for existing attendance
        val existing = attendanceRepository.findByStudentAndTimeslotAndAttendanceDate(student, timeslot, attendanceDate)
        return if (existing != null) {
            existing.status = status
            attendanceRepository.save(existing)
        } else {
            val attendance = Attendance(
                student = student,
                timeslot = timeslot,
                attendanceDate = attendanceDate,
                status = status
            )
            attendanceRepository.save(attendance)
        }
    }

    // New: mark attendance by student id
    fun markAttendanceByStudent(request: MarkAttendanceByStudentRequest): Attendance {
        val (studentId, timeslotId, attendanceDate, status) = request
        val student = studentRepository.findById(studentId).orElseThrow { IllegalArgumentException("Student with id $studentId not found") }
        val timeslot = timeslotRepository.findById(timeslotId)
            .orElseThrow { IllegalArgumentException("Timeslot with id $timeslotId not found") }

        val existing = attendanceRepository.findByStudentAndTimeslotAndAttendanceDate(student, timeslot, attendanceDate)
        return if (existing != null) {
            existing.status = status
            attendanceRepository.save(existing)
        } else {
            val attendance = Attendance(
                student = student,
                timeslot = timeslot,
                attendanceDate = attendanceDate,
                status = status
            )
            attendanceRepository.save(attendance)
        }
    }

    fun updateAttendance(attendanceId: Long, status: Attendance.AttendanceStatus): Attendance {
        val attendance = attendanceRepository.findById(attendanceId)
            .orElseThrow { IllegalArgumentException("Attendance with id $attendanceId not found") }
        attendance.status = status
        return attendanceRepository.save(attendance)
    }
}
