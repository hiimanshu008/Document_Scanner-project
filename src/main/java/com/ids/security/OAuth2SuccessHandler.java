package com.ids.security;

import com.ids.model.UserEntity;
import com.ids.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final String frontendUrl;

    public OAuth2SuccessHandler(UserRepository userRepository, JwtService jwtService,
                                @Value("${app.frontend.url:http://localhost:3000}") String frontendUrl) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = extractEmail(oauthUser);
        String name = extractName(oauthUser);

        if (email == null || email.isBlank()) {
            response.sendError(400, "Email not available from provider");
            return;
        }

        UserEntity user = userRepository.findByEmail(email).orElseGet(() -> {
            UserEntity u = new UserEntity();
            u.setEmail(email);
            u.setProvider("google");
            u.setRoles(Set.of("USER"));
            return u;
        });
        if (name != null && !name.isBlank()) {
            user.setName(name);
        }
        user.setProvider("google");
        userRepository.save(user);

        String token = jwtService.generate(email, Map.of("name", Optional.ofNullable(user.getName()).orElse("")));
        String redirect = frontendUrl.endsWith("/") ? frontendUrl + "auth/callback" : frontendUrl + "/auth/callback";
        redirect += "?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
        response.sendRedirect(redirect);
    }

    private String extractEmail(OAuth2User user) {
        if (user instanceof OidcUser oidc) {
            return oidc.getEmail();
        }
        Object email = user.getAttributes().get("email");
        return email == null ? null : email.toString();
    }

    private String extractName(OAuth2User user) {
        if (user instanceof OidcUser oidc) {
            return oidc.getFullName();
        }
        Object name = user.getAttributes().get("name");
        if (name == null && user instanceof DefaultOAuth2User d) {
            name = d.getName();
        }
        return name == null ? null : name.toString();
    }
}
