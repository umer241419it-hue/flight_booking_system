package com.flightbooking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                // 1. Permit only the core public/static files
                .requestMatchers(
                    "/", "/index.html", "/style.css", "/app.js", 
                    "/login.html"
                ).permitAll()
                // 2. Permit the public APIs
                .requestMatchers("/api/flights", "/api/auth/me").permitAll()
                
                // 3. All other requests (including /history.html, /history.js,
                //    /api/bookings, and /api/bookings/my-history)
                //    must be authenticated.
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login.html?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))
                .logoutSuccessUrl("/login.html?logout=true")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.builder().username("user").password(passwordEncoder().encode("password")).roles("USER").build();
        UserDetails mohammad = User.builder().username("mohammad").password(passwordEncoder().encode("password")).roles("USER").build();
        UserDetails tauhid = User.builder().username("tauhid").password(passwordEncoder().encode("password")).roles("USER").build();
        UserDetails zaid = User.builder().username("zaid").password(passwordEncoder().encode("password")).roles("USER").build();
        UserDetails sufiyan = User.builder().username("sufiyan").password(passwordEncoder().encode("password")).roles("USER").build();
        
        return new InMemoryUserDetailsManager(user, mohammad, tauhid, zaid, sufiyan);
    }
}