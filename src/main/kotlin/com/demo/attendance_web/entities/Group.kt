package com.demo.attendance_web.entities

import jakarta.persistence.*

@Entity
@Table(name = "groups")
data class Group(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true)
    val name: String,

    @OneToMany(mappedBy = "group")
    val timeslots: List<Timeslot> = emptyList()
)