package com.example.filmonerisistemi.user

import com.example.filmonerisistemi.repository.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userRepository: UserRepository
) {

    /**
     * Sadece geçerli JWT Token ile erişilebilen test endpoint'i.
     * SecurityContextHolder'dan giriş yapmış kullanıcının adını okur.
     */
    @GetMapping("/me")
    fun getMyProfile(): ResponseEntity<Any> {
        val authentication = SecurityContextHolder.getContext().authentication
        val username = authentication?.name ?: return ResponseEntity.status(401).body("Yetkisiz erişim")

        val user = userRepository.findByUsername(username)
            ?: return ResponseEntity.notFound().build()

        // Test amaçlı kullanıcının temel bilgilerini dönüyoruz (PasswordHash hariç)
        val response = mapOf(
            "id" to user.id,
            "username" to user.username,
            "email" to user.email,
            "role" to user.role.name,
            "message" to "Tebrikler! JWT Token başarıyla doğrulandı ve korumalı alana eriştiniz."
        )

        return ResponseEntity.ok(response)
    }
}