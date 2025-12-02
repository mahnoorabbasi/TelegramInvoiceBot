package com.mmc.bot.app.service;

import com.mmc.bot.app.config.SecretsConfig;
import com.mmc.bot.app.model.Invoice;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ZohoBooksService {
    private final SecretsConfig secretsConfig;
    private final ZohoAuthService zohoAuthService;


    // Get invoice by number for a customer
    public Invoice getInvoiceByNumber(String invoiceNumber, String customerId) {
        String accessToken = zohoAuthService.getAccessToken();

        String url = "https://books.zoho.com/api/v3/invoices"
                + "?organization_id=" + secretsConfig.getZohoOrganizationId()
                + "&customer_id=" + customerId
                + "&invoice_number=" + invoiceNumber;

        Map<String, Object> response = WebClient.create()
                .get()
                .uri(url)
                .header("Authorization", "Zoho-oauthtoken " + accessToken)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        // parse JSON into Invoice object
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(invoiceNumber);
        if (response.containsKey("invoices")) {
            Map inv = ((java.util.List<Map>) response.get("invoices")).get(0);
            invoice.setTotalAmount((Double) inv.get("total"));
            invoice.setStatus((String) inv.get("status"));
        }
        return invoice;
    }
}
