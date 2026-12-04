package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
public class AppUrlServiceImpl implements AppUrlService {

    private final String publicBaseUrl;
    private final String resetPath;

    public AppUrlServiceImpl(@Value("${app.public-base-url}") String publicBaseUrl,
                             @Value("${app.password-reset.path}") String resetPath) {
        this.publicBaseUrl = publicBaseUrl;
        this.resetPath = resetPath;
    }

    @Override
    public String buildResetUrl(String rawToken) {
        return buildUrl(resetPath, Map.of("token", rawToken));
    }

    @Override
    public String buildUrl(String path, Map<String, String> queryParams) {
        var builder = UriComponentsBuilder.fromUriString(publicBaseUrl).path(path);
        if (queryParams != null) {
            queryParams.forEach((name, value) -> builder.queryParam(name, value));
        }
        return builder.build().encode().toUriString();
    }
}