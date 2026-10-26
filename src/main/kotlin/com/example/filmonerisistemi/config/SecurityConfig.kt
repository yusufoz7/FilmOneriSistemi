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
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { session ->
                // JWT kullandığımız için Stateless (Oturumsuz) mimari
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            .authorizeHttpRequests { auth ->
                auth
                    // Herkese açık endpointler
                    .requestMatchers("/api/v1/auth/**").permitAll()
                    .requestMatchers("/api/v1/movies/search", "/api/v1/movies/{id}").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/movies/*/ratings/**").permitAll()
                    .requestMatchers("/error").permitAll() // Hata sayfalarına yönlendirmeye izin ver

                    // Kalanlar tokenlı endpointler
                    .anyRequest().authenticated()
            }
            // Filtremizi UsernamePasswordAuthenticationFilter'dan hemen önceye ekliyoruz
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}
