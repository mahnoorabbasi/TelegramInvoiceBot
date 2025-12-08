package com.mmc.bot.app.service;

import com.mmc.bot.app.config.SecretsConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Getter
@Slf4j
public class ZohoAuthService {

    private final SecretsConfig secretsConfig;

    private String accessToken;
    private long tokenExpiryTimeMillis;

    /**
     * Get a valid access token, refresh if expired
     */
    public String getAccessToken() {

        if (accessToken == null || System.currentTimeMillis() >= tokenExpiryTimeMillis) {
            refreshAccessToken();
        }
        return accessToken;
    }

    /**
     * Use the refresh token to get a new access token
     */
    private void refreshAccessToken() {
        String url = "https://accounts.zoho.com/oauth/v2/token";
        log.info("Refreshing Zoho access token with client_id={}", secretsConfig.getZohoClientId());



        Map<String, Object> response = WebClient.create()
                .post()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("accounts.zoho.com")
                        .path("/oauth/v2/token")
                        .queryParam("refresh_token", secretsConfig.getZohoRefreshToken())
                        .queryParam("client_id", secretsConfig.getZohoClientId())
                        .queryParam("client_secret", secretsConfig.getZohoClientSecret())
                        .queryParam("grant_type", "refresh_token")
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Map.class)
                .block();


        this.accessToken = (String) response.get("access_token");

        // expires_in is in seconds, convert to millis
        Integer expiresIn = (Integer) response.get("expires_in");
        this.tokenExpiryTimeMillis = System.currentTimeMillis() + (expiresIn - 60) * 1000L;
        // subtract 60s buffer to avoid token expiry during use
    }
}
