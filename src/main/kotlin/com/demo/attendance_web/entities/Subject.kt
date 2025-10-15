package com.demo.attendance_web.entities

import com.demo.attendance_web.entities.Timeslot
import jakarta.persistence.*

@Entity
@Table(name = "subjects")
data class Subject(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true)
    val name: String,

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    @com.fasterxml.jackson.annotation.JsonBackReference
    val teacher: Teacher,

    @OneToMany(mappedBy = "subject")
    val timeslots: List<Timeslot> = emptyList()
)