package com.example.filmonerisistemi.config

import com.example.filmonerisistemi.security.JwtAuthenticationFilter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthFilter: JwtAuthenticationFilter
) {

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration().apply {
            // Yaygın frontend geliştirme portlarının tamamına izin ver
            allowedOrigins = listOf(
                "http://localhost:3000", // Next.js / Create React App
                "http://localhost:5173", // Vite (React / Vue)
                "http://localhost:4200", // Angular
                "http://127.0.0.1:5500"  // VS Code Live Server (HTML/JS)
            )
            allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
            allowedHeaders = listOf("Authorization", "Content-Type", "Accept")
            allowCredentials = true
        }

        return UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration("/**", configuration)
        }
    }

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .cors { it.configurationSource(corsConfigurationSource()) }
            .csrf { it.disable() }
            .sessionManagement { session ->
                // JWT kullandığımız için Stateless (Oturumsuz) mimari
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            .authorizeHttpRequests { auth ->
                auth
                    // Tarayıcı preflight (OPTIONS) isteklerine izin ver
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                    // Herkese açık endpointler
                    .requestMatchers("/api/v1/auth/**").permitAll()
                    .requestMatchers("/api/v1/movies/search", "/api/v1/movies/{id}").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/movies/*/ratings/**").permitAll()
                    .requestMatchers("/error").permitAll()
                    .requestMatchers("/api/v1/home").permitAll()

                    // Kalanlar tokenlı endpointler
                    .anyRequest().authenticated()
            }
            // Filtremizi UsernamePasswordAuthenticationFilter'dan hemen önceye ekliyoruz
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}