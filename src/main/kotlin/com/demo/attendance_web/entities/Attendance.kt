package com.demo.attendance_web.entities

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(
    name = "attendances",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["student_id", "timeslot_id", "attendance_date"])
    ]
)
data class Attendance(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne
    @JoinColumn(name = "student_id")
    val student: Student,

    @ManyToOne
    @JoinColumn(name = "timeslot_id")
    val timeslot: Timeslot,

    val attendanceDate: LocalDate,

    @Enumerated(EnumType.STRING)
    var status: AttendanceStatus,

    val recordedAt: LocalDateTime = LocalDateTime.now()
) {
    enum class AttendanceStatus {
        PRESENT, LATE, ABSENT
    }
}
