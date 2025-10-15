package com.demo.attendance_web.repository

import com.demo.attendance_web.entities.Group
import org.springframework.data.jpa.repository.JpaRepository

interface GroupRepository : JpaRepository<Group, Long> {
    fun findByName(name: String): Group?
    fun existsByName(name: String): Boolean
}