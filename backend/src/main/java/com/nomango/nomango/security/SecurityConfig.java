package com.nomango.nomango.security;

import com.nomango.nomango.repository.UserRepository;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;
    private final List<String> allowedOrigins;

    public SecurityConfig(
            JwtProvider jwtProvider,
            UserRepository userRepository,
            @Value("${app.cors.allowed-origins}") String allowedOrigins
    ) {
        this.jwtProvider = jwtProvider;
        this.userRepository = userRepository;
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isBlank())
                .toList();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        PathPatternRequestMatcher.Builder paths =
                PathPatternRequestMatcher.withDefaults();

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        .requestMatchers(
                                paths.matcher(HttpMethod.OPTIONS, "/**")
                        ).permitAll()

                        .requestMatchers(
                                "/api/auth/**",
                                "/api/email/**",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        .requestMatchers(
                                paths.matcher(HttpMethod.GET, "/api/places"),
                                paths.matcher(HttpMethod.GET, "/api/places/search"),
                                paths.matcher(HttpMethod.GET, "/api/places/engagement"),
                                paths.matcher(HttpMethod.GET, "/api/home/rankings"),
                                paths.matcher(HttpMethod.GET, "/api/places/{placeId}"),
                                paths.matcher(HttpMethod.GET, "/api/places/{placeId}/reviews"),
                                paths.matcher(HttpMethod.GET, "/api/places/{placeId}/reviews/paged"),
                                paths.matcher(HttpMethod.GET, "/api/recommendations"),
                                paths.matcher(HttpMethod.GET, "/api/destinations"),
                                paths.matcher(HttpMethod.GET, "/api/destinations/{code}"),
                                paths.matcher(HttpMethod.GET, "/api/destinations/{code}/places")
                        ).permitAll()

                        .requestMatchers("/api/inquiries/admin/**").hasRole("ADMIN")

                        .requestMatchers(
                                paths.matcher(HttpMethod.POST, "/api/places"),
                                paths.matcher(HttpMethod.POST, "/api/places/{placeId}")
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                paths.matcher(HttpMethod.PUT, "/api/places"),
                                paths.matcher(HttpMethod.PUT, "/api/places/**")
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                paths.matcher(HttpMethod.PATCH, "/api/places"),
                                paths.matcher(HttpMethod.PATCH, "/api/places/**")
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                paths.matcher(HttpMethod.DELETE, "/api/places"),
                                paths.matcher(HttpMethod.DELETE, "/api/places/**")
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        new CorsFilter(corsConfigurationSource()),
                        UsernamePasswordAuthenticationFilter.class
                )
                .addFilterBefore(
                        new JwtFilter(jwtProvider, userRepository),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowCredentials(true);
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedHeaders(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
