package com.example.filmonerisistemi.controller

import com.example.filmonerisistemi.dto.UserProfileDto
import com.example.filmonerisistemi.service.UserProfileService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/users")
class UserProfileController(
    private val userProfileService: UserProfileService
) {

    private fun getAuthenticatedUsername(): String {
        return SecurityContextHolder.getContext().authentication?.name
            ?: throw IllegalStateException("Oturum açmış kullanıcı bulunamadı!")
    }

    /**
     * Giriş yapan kullanıcının profil bilgilerini, istatistiklerini ve son aktivitelerini döner. Korumalı
     */
    @GetMapping("/profile")
    fun getProfile(): ResponseEntity<UserProfileDto> {
        val username = getAuthenticatedUsername()
        val profile = userProfileService.getUserProfile(username)
        return ResponseEntity.ok(profile)
    }
}