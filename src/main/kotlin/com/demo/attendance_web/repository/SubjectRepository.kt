package com.demo.attendance_web.repository

import com.demo.attendance_web.entities.Subject
import org.springframework.data.jpa.repository.JpaRepository

interface SubjectRepository : JpaRepository<Subject, Long> {
    fun findByName(name: String): Subject?
    fun existsByName(name: String): Boolean
}