package com.mmc.bot.app.service;

import com.mmc.bot.app.model.Client;
import com.mmc.bot.app.model.Invoice;
import com.mmc.bot.app.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TelegramService {

    private final ClientRepository clientRepository;
    private final ZohoBooksService zohoBooksService;
    private final String botToken = "YOUR_TELEGRAM_BOT_TOKEN";

    public void handleMessage(Long telegramUserId, String text) {
        Optional<Client> clientOpt = clientRepository.findByTelegramUserId(String.valueOf(telegramUserId));
        if (clientOpt.isEmpty()) {
            // not registered
            sendMessage(telegramUserId, "You are not registered. Please enter your secret code.");
            return;
        }

        Client client = clientOpt.get();

        if (text.startsWith("/invoice")) {
            String invoiceNumber = text.split(" ")[1];
            Invoice invoice = zohoBooksService.getInvoiceByNumber(invoiceNumber, client.getZohoCustomerId());
            String reply = "Invoice: " + invoice.getInvoiceNumber() + "\n"
                    + "Total: " + invoice.getTotalAmount() + "\n"
                    + "Status: " + invoice.getStatus();
            sendMessage(telegramUserId, reply);
        } else {
            sendMessage(telegramUserId, "Unknown command. Use /invoice INVOICE_NUMBER");
        }
    }

    private void sendMessage(Long chatId, String text) {
        String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";
        WebClient.create()
                .post()
                .uri(url)
                .bodyValue(Map.of("chat_id", chatId, "text", text))
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}