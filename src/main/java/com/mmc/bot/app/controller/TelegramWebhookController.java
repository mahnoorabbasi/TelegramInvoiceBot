package com.mmc.bot.app.controller;

import com.mmc.bot.app.model.TelegramUpdate;
import com.mmc.bot.app.service.TelegramService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/telegram")
@RequiredArgsConstructor
public class TelegramWebhookController {

    private final TelegramService telegramService;

    @PostMapping("/webhook")
    public void receiveUpdate(@RequestBody TelegramUpdate update) {
        if (update.getMessage() != null) {
            Long chatId = update.getMessage().getFrom().getId();
            String text = update.getMessage().getText();
            telegramService.handleMessage(chatId, text);
        }
    }
}
