package com.example.filmonerisistemi.controller

import com.example.filmonerisistemi.dto.HomeResponseDto
import com.example.filmonerisistemi.service.HomeService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/home")
class HomeController(
    private val homeService: HomeService
) {

    /**
     * Uygulama ana sayfası için tüm vitrin verilerini tek istekle döner.
     * Herkese açık endpoint
     */
    @GetMapping
    fun getHomeFeed(): ResponseEntity<HomeResponseDto> {
        val feed = homeService.getHomeFeed()
        return ResponseEntity.ok(feed)
    }
}