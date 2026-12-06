package io.ssaisriharsha.heimdall.security;

import io.ssaisriharsha.heimdall.security.Filters.JwtFilter;
import io.ssaisriharsha.heimdall.security.Filters.RefreshTokenFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity(debug = true)
@EnableMethodSecurity
@RequiredArgsConstructor
@EnableJpaAuditing
public class SecurityConfig {
    private final JwtFilter jwtFilter;
    private final AuthenticationEntryPoint authenticationEntryPoint;
    private final RefreshTokenFilter refreshTokenFilter;

    @Bean
    @Order(1)
    public SecurityFilterChain specialFilterChain(HttpSecurity http) {
        return http
                .securityMatcher("/api/auth/refresh")
                .authorizeHttpRequests(req->
                        req.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                .anyRequest().permitAll())
                .sessionManagement(s->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(RequestCacheConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(c->c.configurationSource(configureCors()))
                .addFilterBefore(refreshTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain publicSecurityFilterChain(HttpSecurity http) {
        return http
                .securityMatcher("/api/auth/signup", "/api/auth/login", "/error", "/test")
                .authorizeHttpRequests(req->
                        req.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                .anyRequest().permitAll())
                .sessionManagement(s->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(RequestCacheConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .cors(c->c.configurationSource(configureCors()))
                .build();
    }

    @Bean
    @Order(3)
    SecurityFilterChain privateSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(RequestCacheConfigurer::disable)
                .authorizeHttpRequests(req->
                        req.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                .anyRequest().authenticated())
                .exceptionHandling(e->
                        e.authenticationEntryPoint(authenticationEntryPoint)
                                .accessDeniedHandler(
                                        (req, res, ex)->
                                                res.sendError(HttpServletResponse.SC_FORBIDDEN)
                                )
                );
        return http.formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(c->c.configurationSource(configureCors()))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<JwtFilter> registerJwtFilter(JwtFilter filter) {
        FilterRegistrationBean<JwtFilter> jwtFilter = new FilterRegistrationBean<>(filter);
        jwtFilter.setEnabled(false);
        return jwtFilter;
    }

    @Bean
    public FilterRegistrationBean<RefreshTokenFilter> registerRefreshTokenFilter(RefreshTokenFilter filter) {
        FilterRegistrationBean<RefreshTokenFilter> refreshTokenFilter = new FilterRegistrationBean<>(filter);
        refreshTokenFilter.setEnabled(false);
        return refreshTokenFilter;
    }

    @Bean
    public CorsConfigurationSource configureCors() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedMethods(List.of("GET", "PUT", "DELETE", "OPTIONS", "PATCH", "POST"));
        config.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE));
        config.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:5173"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
