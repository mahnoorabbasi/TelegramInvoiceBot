package com.mmc.bot.app.service;

import com.mmc.bot.app.model.Client;
import com.mmc.bot.app.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramService {

    private final ClientRepository clientRepository;
    private final ZohoBooksService zohoBooksService;
    @Value("${telegram.botToken}")
    private String botToken;

    public void handleMessage(Long telegramUserId, String text) throws IOException {
        log.info("Inside telegram service");
        Optional<Client> clientOpt = clientRepository.findByTelegramUserId(String.valueOf(telegramUserId));
        if (clientOpt.isEmpty()) {
            // not registered
            sendMessage(telegramUserId, "You are not registered. Please enter your secret code.");
            return;
        }

        Client client = clientOpt.get();

        if (text.startsWith("/invoice")) {
            String invoiceNumber = text.split(" ")[1];
            InputStream invoiceStream = zohoBooksService.getInvoiceByNumber(invoiceNumber, client.getZohoCustomerId());

            String url = "https://api.telegram.org/bot" + botToken + "/sendDocument";

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("chat_id", telegramUserId);
            body.add("caption", "Here is your invoice");
            body.add("document", new ByteArrayResource(invoiceStream.readAllBytes()) {
                @Override
                public String getFilename() {
                    return invoiceNumber + ".pdf"; // filename to show in Telegram
                }
            });
            sendMessageAsDocument(telegramUserId,body);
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
    private void sendMessageAsDocument(Long chatId, MultiValueMap<String, Object>  body) {
        String url = "https://api.telegram.org/bot" + botToken + "/sendDocument";
        WebClient.create()
                .post()
                .uri(url)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}