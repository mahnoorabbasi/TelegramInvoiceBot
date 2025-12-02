package com.mmc.bot.app.repository;

import com.mmc.bot.app.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByTelegramUserId(String telegramUserId);
}
