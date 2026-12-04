package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.PasswordResetToken;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.PasswordResetTokenRepository;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final int TOKEN_BYTES = 32;
    private static final int TOKEN_TTL_MINUTES = 45;
    private static final int PASSWORD_EXPIRY_DAYS = 90;

    private final SecureRandom random = new SecureRandom();
    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final AppUrlService urls;
    private final MailService mail;
    private final MessageSource messages;

    public PasswordResetServiceImpl(UserRepository users,
                                    PasswordResetTokenRepository tokens,
                                    PasswordEncoder passwordEncoder,
                                    AppUrlService urls,
                                    MailService mail,
                                    MessageSource messages) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.urls = urls;
        this.mail = mail;
        this.messages = messages;
    }

    @Override
    @Transactional
    public void requestPasswordReset(String email, String requestIp, String userAgent) {
        var user = users.findOneByEmailIgnoreCase(email.trim()).orElse(null);
        if (user == null || !user.isActive()) {
            return;
        }

        var now = LocalDateTime.now();
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        tokens.invalidateAllActiveTokensForUser(user.getId(), now);

        var token = new PasswordResetToken();
        token.setUser(user);
        token.setTokenHash(hashToken(rawToken));
        token.setCreatedAt(now);
        token.setExpiresAt(now.plusMinutes(TOKEN_TTL_MINUTES));
        token.setRequestIp(truncate(requestIp, 45));
        token.setUserAgent(truncate(userAgent, 255));
        tokens.save(token);

        var locale = LocaleContextHolder.getLocale();
        var variables = Map.<String, Object>of(
                "title", messages.getMessage("mail.passwordreset.title", null, locale),
                "intro", messages.getMessage("mail.passwordreset.intro", null, locale),
                "ctaText", messages.getMessage("mail.passwordreset.cta", null, locale),
                "ctaUrl", urls.buildResetUrl(rawToken),
                "note", messages.getMessage("mail.passwordreset.note",
                        new Object[]{TOKEN_TTL_MINUTES}, locale)
        );
        mail.sendTemplate(user.getEmail(), "mail.passwordreset.subject",
                "mail/password-reset", variables, locale);
    }

    @Override
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        if (newPassword.length() < 8
                || newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña no tiene una longitud válida");
        }

        String tokenHash = hashToken(rawToken);
        String email = tokens.findUserEmailByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido o caducado"));
        var user = users.findOneByEmailIgnoreCase(email)
                .filter(account -> account.isActive())
                .orElseThrow(() -> new IllegalArgumentException("Token inválido o caducado"));
        var token = tokens.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido o caducado"));

        var now = LocalDateTime.now();
        if (!user.getId().equals(token.getUser().getId())
                || token.isUsed() || !now.isBefore(token.getExpiresAt())) {
            throw new IllegalArgumentException("Token inválido o caducado");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setLastPasswordChange(now);
        user.setPasswordExpiresAt(now.plusDays(PASSWORD_EXPIRY_DAYS));
        user.setMustChangePassword(false);
        user.setFailedLoginAttempts(0);
        user.setAccountNonLocked(true);
        token.setUsedAt(now);
    }

    private String hashToken(String rawToken) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }

    private String truncate(String value, int maxLength) {
        return value == null ? null : value.substring(0, Math.min(value.length(), maxLength));
    }
}