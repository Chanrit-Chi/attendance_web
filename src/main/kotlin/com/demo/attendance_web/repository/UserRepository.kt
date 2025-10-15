package com.demo.attendance_web.repository

import com.demo.attendance_web.entities.User
import org.springframework.data.jpa.repository.JpaRepository


interface UserRepository : JpaRepository<User, Long> {
    fun findByEmail(email: String): User?
    fun findByActiveTrue(): List<User>
    fun existsByEmail(email: String): Boolean
}
