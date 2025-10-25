package com.demo.attendance_web.repository

import com.demo.attendance_web.entities.Student
import com.demo.attendance_web.entities.User
import com.demo.attendance_web.entities.Group
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface StudentRepository : JpaRepository<Student, Long> {
    @Query("SELECT s FROM students s WHERE s.user.email = :email")
    fun findByUserEmail(@Param("email") email: String): Student?

    @Query("SELECT s FROM students s WHERE s.user.name = :name")
    fun findByUserName(@Param("name") name: String): List<Student>

    fun existsByUser(savedUser: User): Boolean

    // Added: derived query to find student by the user's id
    fun findByUserId(userId: Long): Student?

    // Added: find all students in a group
    fun findByGroup(group: Group): List<Student>
}