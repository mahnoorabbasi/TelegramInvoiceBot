package com.mmc.bot.app.model;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class TelegramUpdate {
    private Long update_id;
    private TelegramMessage message;

    @Getter
    @Setter
    public static class TelegramMessage {
        private Long message_id;
        private TelegramUser from;
        private String text;
        private Long chatId;

        @Getter @Setter
        public static class TelegramUser {
            private Long id;
            private String first_name;
        }
    }
}