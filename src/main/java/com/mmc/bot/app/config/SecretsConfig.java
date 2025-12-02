package com.mmc.bot.app.config;

import lombok.Getter;
import org.springframework.stereotype.Component;

@Getter
@Component
public class SecretsConfig {

    public String getTelegramBotToken() {
        return System.getenv("TELEGRAM_BOT_TOKEN");
    }

    public String getZohoClientId() {
        return System.getenv("ZOHO_CLIENT_ID");
    }

    public String getZohoClientSecret() {
        return System.getenv("ZOHO_CLIENT_SECRET");
    }

    public String getZohoRefreshToken() {
        return System.getenv("ZOHO_REFRESH_TOKEN");
    }

    public String getZohoOrganizationId() {
        return System.getenv("ZOHO_ORG_ID");
    }
}