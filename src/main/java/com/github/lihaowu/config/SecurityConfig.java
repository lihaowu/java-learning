package com.github.lihaowu.config;

import com.github.lihaowu.filter.JwtAuthenticationFilter;
import com.github.lihaowu.service.TokenBlacklistService;
import com.github.lihaowu.utils.JwtUtil;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.boot.actuate.context.ShutdownEndpoint;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 配置：
 * 1. 无状态会话 + JWT Bearer Token 认证（JwtAuthenticationFilter）
 * 2. 表单登录（/login.html）
 * 3. shutdown 端点限 ACTUATOR_ADMIN 角色，其余 actuator 端点放行
 * 4. 静态资源、/auth/**、Swagger 放行，其余请求需认证
 *
 * <p>方法级安全注解已全部开启（类上的 {@link EnableMethodSecurity}）：
 * <ul>
 *   <li>{@code @PreAuthorize / @PostAuthorize}：SpEL 表达式，如
 *       {@code @PreAuthorize("hasRole('ADMIN')")}、{@code @PreAuthorize("hasRole('ADMIN') or #username == authentication.name")}</li>
 *   <li>{@code @Secured("ROLE_ADMIN")}：Spring Security 自带注解（securedEnabled）</li>
 *   <li>{@code @RolesAllowed("ROLE_ADMIN")}：JSR-250 注解（jsr250Enabled）</li>
 * </ul>
 * 注解可写在 Controller 或 Service 方法/接口上。</p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           UserDetailsService userDetailsService,
                                           JwtUtil jwtUtil,
                                           TokenBlacklistService tokenBlacklistService,
                                           JwtAuthenticationEntryPoint authenticationEntryPoint,
                                           RestAccessDeniedHandler accessDeniedHandler) throws Exception {
        JwtAuthenticationFilter jwtAuthenticationFilter =
                new JwtAuthenticationFilter(userDetailsService, jwtUtil, tokenBlacklistService);
        http
                .csrf(AbstractHttpConfigurer::disable) // JWT 无状态认证，关闭 CSRF
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .successForwardUrl("/index")
                        .failureForwardUrl("/login/error"))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/webjars/**").permitAll()
                        .requestMatchers(EndpointRequest.to(ShutdownEndpoint.class)).hasRole("ACTUATOR_ADMIN")
                        .requestMatchers(EndpointRequest.toAnyEndpoint()).permitAll()
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
//                        .requestMatchers("/*").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}