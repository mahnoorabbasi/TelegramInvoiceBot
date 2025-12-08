package com.mmc.bot.app.service;

import com.mmc.bot.app.config.SecretsConfig;
import com.mmc.bot.app.model.Invoice;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ZohoBooksService {
    private final SecretsConfig secretsConfig;
    private final ZohoAuthService zohoAuthService;


    // Get invoice by number for a customer
    public InputStream getInvoiceByNumber(String invoiceNumber, String customerId) {
        String accessToken = zohoAuthService.getAccessToken();
        log.info("getting the invoice nummber using https://www.zohoapis.com/books/v3/invoices");

        String url = "https://www.zohoapis.com/books/v3/invoices"
                +"/"+ invoiceNumber
                + "?organization_id=" + secretsConfig.getZohoOrganizationId();
        log.info("getting the invoice nummber using the full url: "+ url);

        URI uri = UriComponentsBuilder.fromHttpUrl("https://www.zohoapis.com/books/v3/invoices/{invoiceId}")
                .queryParam("organization_id", secretsConfig.getZohoOrganizationId())
                .queryParam("accept", "pdf")  // example additional param
                .buildAndExpand(invoiceNumber)
                .toUri();

        log.info("getting the invoice nummber using the full url: "+ uri.toString());
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(10 * 1024 * 1024)) // 10 MB
                .build();

        WebClient webClient = WebClient.builder()
                .exchangeStrategies(strategies)
                .build();

        byte[] pdfBytes= webClient
                .get()
                .uri(uri)
                .header("Authorization", "Zoho-oauthtoken " + accessToken)
                .retrieve()
                .bodyToMono(byte[] .class)
                .block();

        InputStream pdfStream = new ByteArrayInputStream(pdfBytes);


        return pdfStream;
    }
}
