package com.demo.attendance_web.repository

import com.demo.attendance_web.entities.Group
import com.demo.attendance_web.entities.Timeslot
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate

interface TimeslotRepository : JpaRepository<Timeslot, Long> {
    fun findByGroupAndDate(group: Group, date: LocalDate): List<Timeslot>
    fun findByGroupAndDateAndSession(group: Group, date: LocalDate, session: Int): List<Timeslot>

}