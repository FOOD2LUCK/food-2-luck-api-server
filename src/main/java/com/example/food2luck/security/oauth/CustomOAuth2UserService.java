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

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final AuthRepository authRepository;

    public CustomOAuth2UserService(
            UserRepository userRepository,
            AuthRepository authRepository
    ) {
        this.userRepository = userRepository;
        this.authRepository = authRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {

        OAuth2User oAuth2User = super.loadUser(userRequest);

        String providerUserId = oAuth2User.getAttribute("sub");
        String email = oAuth2User.getAttribute("email");

        Auth auth = authRepository
                .findByProviderAndProviderUserId(
                        Provider.GOOGLE,
                        providerUserId
                )
                .orElse(null);

        User user;

        if (auth == null) {
            user = userRepository.save(
                    new User(User.Role.CUSTOMER)
            );

            authRepository.save(
                    new Auth(
                            user.getUserId(),
                            Provider.GOOGLE,
                            providerUserId,
                            email
                    )
            );
        } else {
            user = userRepository.findById(auth.getUserId())
                    .orElseThrow();
        }

        return new CustomOAuth2User(user);
    }
}

