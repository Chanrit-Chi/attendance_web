package com.demo.attendance_web.repository

import com.demo.attendance_web.entities.Attendance
import com.demo.attendance_web.entities.Student
import com.demo.attendance_web.entities.Timeslot
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate

interface AttendanceRepository : JpaRepository<Attendance, Long> {
    fun findByStudentAndTimeslotAndAttendanceDate(
        student: Student,
        timeslot: Timeslot,
        attendanceDate: LocalDate
    ): Attendance?

    fun findByTimeslotAndAttendanceDate(timeslot: Timeslot, date: LocalDate): List<Attendance>
    fun findByStudentAndAttendanceDateBetween(student: Student, start: LocalDate, end: LocalDate): List<Attendance>

}