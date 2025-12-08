package com.mmc.bot.app.controller;

import com.mmc.bot.app.model.TelegramUpdate;
import com.mmc.bot.app.service.TelegramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/telegram")
@RequiredArgsConstructor
@Slf4j
public class TelegramWebhookController {

    private final TelegramService telegramService;


    @GetMapping
    public String hello(){
        return "Hello World";
    }
    @PostMapping("/webhook")
    public void receiveUpdate(@RequestBody TelegramUpdate update) throws IOException {
        log.info("I am inside the webhook at least");
        log.info(update.toString());
        if (update.getMessage() != null) {
            Long chatId = update.getMessage().getFrom().getId();
            log.info("Telegram user id: "+chatId);
            String text = update.getMessage().getText();
            telegramService.handleMessage(chatId, text);
        }
    }
}
