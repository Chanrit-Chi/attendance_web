package com.demo.attendance_web.entities

import com.demo.attendance_web.entities.Student
import jakarta.persistence.*

@Entity
@Table(name = "groups")
data class Group(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true)
    val name: String,

    @ManyToMany
    @JoinTable(
        name = "group_students",
        joinColumns = [JoinColumn(name = "group_id")],
        inverseJoinColumns = [JoinColumn(name = "student_id")]
    )
    val students: List<Student> = emptyList(),

    @OneToMany(mappedBy = "group")
    val timeslots: List<Timeslot> = emptyList()
)