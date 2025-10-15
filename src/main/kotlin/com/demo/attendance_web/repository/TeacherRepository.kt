package com.demo.attendance_web.repository

import com.demo.attendance_web.entities.Teacher
import com.demo.attendance_web.entities.User
import org.springframework.data.jpa.repository.JpaRepository

interface TeacherRepository : JpaRepository<Teacher, Long> {
    fun findByUserEmail(email: String): Teacher?
    fun existsByUser(user: User): Boolean
}
