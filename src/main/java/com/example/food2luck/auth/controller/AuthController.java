package com.example.food2luck.auth.controller;

import com.example.food2luck.auth.dto.TokenResponse;
import com.example.food2luck.auth.entity.Auth;
import com.example.food2luck.auth.entity.Provider;
import com.example.food2luck.auth.repository.AuthRepository;
import com.example.food2luck.common.web.UnauthorizedException;
import com.example.food2luck.security.jwt.JwtProvider;
import com.example.food2luck.user.entity.User;
import com.example.food2luck.user.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public static final String DEMO_OWNER = "demo-owner";
    public static final String DEMO_CUSTOMER = "demo-customer";

    private final UserRepository userRepository;
    private final AuthRepository authRepository;
    private final JwtProvider jwtProvider;
    private final ObjectProvider<ClientRegistrationRepository> clientRegistrations;
    private final boolean demoEnabled;

    public AuthController(UserRepository userRepository,
                          AuthRepository authRepository,
                          JwtProvider jwtProvider,
                          ObjectProvider<ClientRegistrationRepository> clientRegistrations,
                          @Value("${app.demo.enabled}") boolean demoEnabled) {
        this.userRepository = userRepository;
        this.authRepository = authRepository;
        this.jwtProvider = jwtProvider;
        this.clientRegistrations = clientRegistrations;
        this.demoEnabled = demoEnabled;
    }

    /** Which login buttons work on this server. */
    @GetMapping("/providers")
    public Map<String, Boolean> providers() {
        Set<String> ids = new HashSet<>();
        if (clientRegistrations.getIfAvailable() instanceof InMemoryClientRegistrationRepository repo) {
            for (ClientRegistration r : repo) ids.add(r.getRegistrationId());
        }
        return Map.of(
                "google", ids.contains("google"),
                "kakao", ids.contains("kakao"),
                "demo", demoEnabled
        );
    }

    /** Logs in as the sample owner or customer that the demo data belongs to. */
    @PostMapping("/demo/login")
    @Transactional
    public TokenResponse demoLogin(@RequestBody Map<String, String> body) {
        requireDemo();
        boolean owner = "OWNER".equalsIgnoreCase(body.getOrDefault("role", "CUSTOMER"));
        String key = owner ? DEMO_OWNER : DEMO_CUSTOMER;
        User user = authRepository.findByProviderAndProviderUserId(Provider.DEMO, key)
                .map(a -> userRepository.findById(a.getUserId()).orElseThrow())
                .orElseThrow(() -> new IllegalStateException("데모 계정이 없습니다."));
        return tokens(user);
    }

    /** Creates a new empty member, to try the sign-up screens without social login. */
    @PostMapping("/demo/signup")
    @Transactional
    public TokenResponse demoSignup() {
        requireDemo();
        User user = userRepository.save(new User(User.Role.CUSTOMER));
        authRepository.save(new Auth(user.getUserId(), Provider.DEMO, "new-" + UUID.randomUUID(), null));
        return tokens(user);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody Map<String, String> body) {
        String token = body.get("refresh_token");
        if (token == null || !jwtProvider.validate(token)) {
            throw new UnauthorizedException("다시 로그인해 주세요.");
        }
        User user = userRepository.findById(jwtProvider.getUserId(token))
                .orElseThrow(() -> new UnauthorizedException("다시 로그인해 주세요."));
        return tokens(user);
    }

    private TokenResponse tokens(User user) {
        user.touchLogin();
        userRepository.save(user);
        String role = user.getRole().name();
        return new TokenResponse(
                jwtProvider.createAccessToken(user.getUserId(), role),
                jwtProvider.createRefreshToken(user.getUserId(), role),
                user.getUserId(),
                role);
    }

    private void requireDemo() {
        if (!demoEnabled) throw new IllegalStateException("데모 로그인이 꺼져 있습니다.");
    }
}
