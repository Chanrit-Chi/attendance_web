package com.demo.attendance_web.entities

import com.demo.attendance_web.entities.Subject
import jakarta.persistence.*

@Entity(name = "teachers")
data class Teacher(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    val user: User,

    @OneToMany(mappedBy = "teacher")
    @com.fasterxml.jackson.annotation.JsonManagedReference
    val subjects: List<Subject> = emptyList()
)