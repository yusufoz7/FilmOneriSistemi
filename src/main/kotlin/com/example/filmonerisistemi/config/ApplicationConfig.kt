package com.example.filmonerisistemi.config

import com.example.filmonerisistemi.repository.UserRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException

@Configuration
class ApplicationConfig(
    private val userRepository: UserRepository
) {

    @Bean
    fun userDetailsService(): UserDetailsService {
        return UserDetailsService { username ->
            val user = userRepository.findByUsername(username)
                ?: throw UsernameNotFoundException("Kullanıcı bulunamadı: $username")

            User(
                user.username,
                user.passwordHash,
                listOf(SimpleGrantedAuthority("ROLE_${user.role.name}"))
            )
        }
    }
}