package com.mmc.bot.app.model;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class Invoice {
    private String invoiceNumber;
    private Double totalAmount;
    private String status;
}
