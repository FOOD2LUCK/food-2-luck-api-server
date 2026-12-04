package com.example.food2luck.security.oauth;

import com.example.food2luck.security.jwt.JwtProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** After social login, sends the browser back to the frontend with the tokens in the URL fragment. */
@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final JwtProvider jwtProvider;
    private final String frontendUrl;

    public OAuth2SuccessHandler(JwtProvider jwtProvider, @Value("${app.frontend-url}") String frontendUrl) {
        this.jwtProvider = jwtProvider;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        CustomOAuth2User user = (CustomOAuth2User) authentication.getPrincipal();
        String role = user.getUser().getRole().name();

        String accessToken = jwtProvider.createAccessToken(user.getUserId(), role);
        String refreshToken = jwtProvider.createRefreshToken(user.getUserId(), role);

        response.sendRedirect(frontendUrl + "/oauth/callback#access_token=" + accessToken
                + "&refresh_token=" + refreshToken);
    }
}
