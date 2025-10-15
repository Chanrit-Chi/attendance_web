package com.demo.attendance_web.service

import com.demo.attendance_web.repository.UserRepository
import com.demo.attendance_web.entities.UserRole
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.security.core.userdetails.User as SpringUser

@Service
class CustomUserDetailsService(private val userRepository: UserRepository) : UserDetailsService {

    override fun loadUserByUsername(email: String): UserDetails {
        val user = userRepository.findByEmail(email)
            ?: throw UsernameNotFoundException("User not found with email: $email")

        val roleName = when (user.roles) {
            UserRole.ADMIN -> "ROLE_ADMIN"
            UserRole.TEACHER -> "ROLE_TEACHER"
            UserRole.STUDENT -> "ROLE_STUDENT"
        }
        val authorities = listOf(SimpleGrantedAuthority(roleName))

        return SpringUser(
            user.email,
            user.password,
            authorities
        )
    }

}