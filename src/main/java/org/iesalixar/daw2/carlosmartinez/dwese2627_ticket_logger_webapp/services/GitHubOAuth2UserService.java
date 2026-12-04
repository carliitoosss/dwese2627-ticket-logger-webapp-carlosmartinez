package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import java.util.Arrays;
import java.util.Map;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.DatabaseUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class GitHubOAuth2UserService extends DefaultOAuth2UserService {

    private final DatabaseUserDetailsService databaseUsers;
    private final RestClient restClient = RestClient.create();

    public GitHubOAuth2UserService(DatabaseUserDetailsService databaseUsers) {
        this.databaseUsers = databaseUsers;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) {
        super.loadUser(request);

        GitHubEmail[] emails;
        try {
            emails = restClient.get()
                    .uri("https://api.github.com/user/emails")
                    .headers(headers ->
                            headers.setBearerAuth(request.getAccessToken().getTokenValue()))
                    .retrieve()
                    .body(GitHubEmail[].class);
        } catch (RestClientException e) {
            throw new OAuth2AuthenticationException("github_email_unavailable");
        }

        if (emails == null) {
            throw new OAuth2AuthenticationException("github_email_unavailable");
        }

        String email = Arrays.stream(emails)
                .filter(GitHubEmail::primary)
                .filter(GitHubEmail::verified)
                .map(GitHubEmail::email)
                .findFirst()
                .orElseThrow(() -> new OAuth2AuthenticationException("github_email_unverified"));

        UserDetails account;
        try {
            account = databaseUsers.loadUserByUsername(email);
        } catch (UsernameNotFoundException e) {
            throw new OAuth2AuthenticationException("github_account_not_registered");
        }

        if (!account.isEnabled() || !account.isAccountNonLocked()) {
            throw new OAuth2AuthenticationException("github_account_unavailable");
        }

        return new DefaultOAuth2User(
                account.getAuthorities(),
                Map.of("email", account.getUsername()),
                "email");
    }

    public record GitHubEmail(String email, boolean primary, boolean verified) {
    }
}