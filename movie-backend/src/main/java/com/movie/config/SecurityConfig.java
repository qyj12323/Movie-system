package com.movie.config;

import com.movie.security.JsonAccessDeniedHandler;
import com.movie.security.JsonAuthenticationEntryPoint;
import com.movie.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;
    private final CorsConfigurationSource corsConfigurationSource;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(c -> c.configurationSource(corsConfigurationSource))
                .authorizeHttpRequests(reg -> reg
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // 认证相关（匿名）
                        .requestMatchers(HttpMethod.POST, "/register", "/login", "/logout", "/password/reset", "/sms/send").permitAll()
                        .requestMatchers(HttpMethod.GET, "/register/check-phone", "/security-question").permitAll()

                        // 电影：必须先写更具体的路径，避免被 /movies/* 误放行
                        .requestMatchers(HttpMethod.GET, "/movies/wishes").authenticated()
                        .requestMatchers(HttpMethod.GET, "/movies/*/comments", "/movies/*", "/movies").permitAll()

                        .requestMatchers(HttpMethod.GET, "/news/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/cinemas/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/cinemas/locate-region").permitAll()

                        .requestMatchers(HttpMethod.GET, "/schedules/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/orders/sold-seats/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/proxy/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()

                        .requestMatchers("/admin/system/**").hasAuthority("ROLE_SYSTEM_ADMIN")
                        .requestMatchers("/admin/cinemas/**").hasAuthority("ROLE_CINEMA_ADMIN")

                        .requestMatchers("/orders/**", "/user/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/movies/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/movies/**").authenticated()

                        .requestMatchers(HttpMethod.POST, "/news/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/news/**").authenticated()

                        .anyRequest().authenticated()
                )
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
