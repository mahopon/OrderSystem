package com.tcyao.OrderingSystem.common.config;

import com.tcyao.OrderingSystem.common.middleware.TrailingSlashNormalizationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, TrailingSlashNormalizationFilter trailingSlashNormalizationFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(trailingSlashNormalizationFilter, SecurityContextHolderFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/user/register", "/user/login").permitAll()
                        .requestMatchers("/api/chat/health").permitAll()
                        .requestMatchers("/api/chat", "/api/chat/**").authenticated()
                        .requestMatchers("/public","/status/**", "/error", "/csrf", "/swagger-ui/**", "/v3/**", "/api/**").permitAll()
                        // Actuator lives on a separate management port (see management.server.port),
                        // so it is not served by this chain and is protected at the network layer.
                        .anyRequest().authenticated()
                )
//                .formLogin(form -> form.loginPage("/user/login").permitAll()) // Only usable if from a form (url-encoded)
                .logout(logout -> logout.logoutUrl("/user/logout").logoutSuccessUrl("/").logoutSuccessHandler((req,res,auth) -> res.setStatus(HttpServletResponse.SC_NO_CONTENT)));

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//    @Bean
//    UserDetailsService userDetailsService(UserRepository userRepository) {
//        return email -> userRepository
//                .findByEmail(email)
//                .map(user -> User.withUsername(user.getEmail())
//                        .password(user.getHashedPassword())
//                        .roles("USER")
//                        .build())
//                .orElseThrow(() -> new UsernameNotFoundException(email));
//    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}
