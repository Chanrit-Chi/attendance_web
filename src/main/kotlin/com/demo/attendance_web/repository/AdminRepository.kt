package com.demo.attendance_web.repository

import com.demo.attendance_web.entities.Admin
import org.springframework.data.jpa.repository.JpaRepository

interface AdminRepository : JpaRepository<Admin, Long> {
    fun findByUserEmail(email: String): Admin?
}

