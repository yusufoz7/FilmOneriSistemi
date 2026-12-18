package com.example.filmonerisistemi.auth

import com.example.filmonerisistemi.dto.AuthResponse
import com.example.filmonerisistemi.dto.LoginRequest
import com.example.filmonerisistemi.dto.RegisterRequest
import com.example.filmonerisistemi.repository.UserRepository
import com.example.filmonerisistemi.security.JwtService
import com.example.filmonerisistemi.user.User
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {

    fun register(request: RegisterRequest): AuthResponse {
        val cleanUsername = request.username.trim()
        val cleanEmail = request.email.trim().lowercase()

        if (cleanUsername.length < 3) {
            throw IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır!")
        }

        val gmailRegex = Regex("^[A-Za-z0-9._%+-]+@gmail\\.com$")
        if (!gmailRegex.matches(cleanEmail)) {
            throw IllegalArgumentException("Lütfen geçerli bir @gmail.com adresi girin!")
        }

        if (request.password.length < 6) {
            throw IllegalArgumentException("Şifre en az 6 karakter olmalıdır!")
        }

        if (userRepository.existsByUsername(cleanUsername)) {
            throw IllegalArgumentException("Bu kullanıcı adı zaten alınmış!")
        }
        if (userRepository.existsByEmail(cleanEmail)) {
            throw IllegalArgumentException("Bu e-posta adresi zaten kullanımda!")
        }

        val user = User(
            username = cleanUsername,
            email = cleanEmail,
            passwordHash = passwordEncoder.encode(request.password)!!
        )

        userRepository.save(user)

        val token = jwtService.generateToken(user.username)
        return AuthResponse(token = token, username = user.username, email = user.email)
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByUsername(request.username)
            ?: throw IllegalArgumentException("Kullanıcı bulunamadı!")

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw IllegalArgumentException("Hatalı şifre!")
        }

        val token = jwtService.generateToken(user.username)
        return AuthResponse(token = token, username = user.username, email = user.email)
    }
}