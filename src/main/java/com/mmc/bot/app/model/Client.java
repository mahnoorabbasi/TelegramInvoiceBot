package com.mmc.bot.app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "telegram_user_id")
    private String telegramUserId;

    @Column(name = "zoho_customer_id")
    private String zohoCustomerId;

    @Column(name = "registered_at")
    private LocalDateTime registeredAt;
}
