package com.example.filmonerisistemi.auth

import com.example.filmonerisistemi.dto.AuthResponse
import com.example.filmonerisistemi.dto.LoginRequest
import com.example.filmonerisistemi.dto.RegisterRequest
import com.example.filmonerisistemi.user.User
import com.example.filmonerisistemi.repository.UserRepository
import com.example.filmonerisistemi.security.JwtService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {

    fun register(request: RegisterRequest): AuthResponse {


        if (userRepository.existsByUsername(request.username)) {
            throw IllegalArgumentException("Bu kullanıcı adı zaten alınmış!")
        }
        if (userRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Bu e-posta adresi zaten kullanımda!")
        }


        val user = User(
            username = request.username,
            email = request.email,
            passwordHash = passwordEncoder.encode(request.password)!!
        )

        userRepository.save(user)

        val token = jwtService.generateToken(user.username)
        return AuthResponse(token = token, username = user.username)
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByUsername(request.username)
            ?: throw IllegalArgumentException("Kullanıcı bulunamadı!")

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw IllegalArgumentException("Hatalı şifre!")
        }

        val token = jwtService.generateToken(user.username)
        return AuthResponse(token = token, username = user.username)
    }
}