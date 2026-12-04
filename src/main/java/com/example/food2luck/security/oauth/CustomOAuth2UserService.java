package com.example.food2luck.security.oauth;

import com.example.food2luck.auth.entity.Auth;
import com.example.food2luck.auth.entity.Provider;
import com.example.food2luck.auth.repository.AuthRepository;
import com.example.food2luck.user.entity.User;
import com.example.food2luck.user.repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final AuthRepository authRepository;

    public CustomOAuth2UserService(UserRepository userRepository, AuthRepository authRepository) {
        this.userRepository = userRepository;
        this.authRepository = authRepository;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        Provider provider = Provider.valueOf(
                userRequest.getClientRegistration().getRegistrationId().toUpperCase());

        String providerUserId;
        String email;
        if (provider == Provider.KAKAO) {
            providerUserId = String.valueOf(oAuth2User.getAttributes().get("id"));
            Object account = oAuth2User.getAttributes().get("kakao_account");
            email = account instanceof Map<?, ?> m && m.get("email") != null ? m.get("email").toString() : null;
        } else {
            providerUserId = oAuth2User.getAttribute("sub");
            email = oAuth2User.getAttribute("email");
        }

        User user = authRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .map(auth -> userRepository.findById(auth.getUserId()).orElseThrow())
                .orElseGet(() -> {
                    // A new member starts as a customer; owner sign-up changes the role.
                    User created = userRepository.save(new User(User.Role.CUSTOMER));
                    authRepository.save(new Auth(created.getUserId(), provider, providerUserId, email));
                    return created;
                });
        user.touchLogin();
        userRepository.save(user);

        return new CustomOAuth2User(user);
    }
}
