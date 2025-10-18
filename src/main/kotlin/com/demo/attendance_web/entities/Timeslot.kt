package com.demo.attendance_web.entities

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalTime

@Entity
@Table(name = "timeslots")
data class Timeslot(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne
    @JoinColumn(name = "group_id")
    val group: Group,

    @ManyToOne
    @JoinColumn(name = "subject_id")
    val subject: Subject,

    val date: LocalDate,
    val session: Int, // 0-9 representing sessions
    val room: String,

    val startTime: LocalTime,
    val endTime: LocalTime
)

enum class session