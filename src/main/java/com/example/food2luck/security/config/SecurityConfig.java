package com.example.food2luck.security.config;

import com.example.food2luck.security.jwt.JwtAuthenticationFilter;
import com.example.food2luck.security.oauth.CustomOAuth2UserService;
import com.example.food2luck.security.oauth.OAuth2SuccessHandler;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final CustomOAuth2UserService oAuth2UserService;
    private final OAuth2SuccessHandler successHandler;
    private final ObjectProvider<ClientRegistrationRepository> clientRegistrations;

    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter,
            CustomOAuth2UserService oAuth2UserService,
            OAuth2SuccessHandler successHandler,
            ObjectProvider<ClientRegistrationRepository> clientRegistrations
    ) {
        this.jwtFilter = jwtFilter;
        this.oAuth2UserService = oAuth2UserService;
        this.successHandler = successHandler;
        this.clientRegistrations = clientRegistrations;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/oauth2/**",
                                "/login/**",
                                "/auth/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/uploads/**",
                                "/error"
                        ).permitAll()
                        // Customers can look around and order by QR without logging in.
                        .requestMatchers(HttpMethod.GET,
                                "/trucks/nearby",
                                "/trucks/{truckId}",
                                "/menus",
                                "/menus/nearby",
                                "/festivals",
                                "/{truckId}/reviews",
                                "/{truckId}/reviews/summary",
                                "/orders/{orderId}",
                                "/orders/{orderId}/eta"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/orders", "/orders/cart").permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> {
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    res.setContentType("application/json;charset=UTF-8");
                    res.getWriter().write("{\"message\":\"로그인이 필요합니다.\"}");
                }))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        // Social login is on only when a google or kakao profile supplies client keys.
        if (clientRegistrations.getIfAvailable() != null) {
            http.oauth2Login(oauth -> oauth
                    .userInfoEndpoint(u -> u.userService(oAuth2UserService))
                    .successHandler(successHandler)
            );
        }

        return http.build();
    }
}
