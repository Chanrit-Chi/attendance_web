package com.demo.attendance_web.controllers

import com.demo.attendance_web.repository.GroupRepository
import com.demo.attendance_web.repository.StudentRepository
import com.demo.attendance_web.repository.SubjectRepository
import com.demo.attendance_web.repository.TimeslotRepository
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import com.demo.attendance_web.entities.Timeslot


@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = ["*"])
class DashboardController
    (
        private val groupRepository: GroupRepository,
        private val subjectRepository: SubjectRepository,
        private val timeslotRepository: TimeslotRepository,
        private val studentRepository: StudentRepository){

    @GetMapping("/groups")
    fun getAllGroups() = groupRepository.findAll()

    @GetMapping("/subjects")
    fun getAllSubjects() = subjectRepository.findAll()

    @GetMapping("/timeslots")
    fun getAllTimeslots(@RequestParam groupId: Long, @RequestParam date: String): List<Timeslot> {
        val group = groupRepository.findById(groupId).orElseThrow { Exception("Group not found") }
        return timeslotRepository.findByGroupAndDate(group, LocalDate.parse(date))
    }
}