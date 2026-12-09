package com.snippet.gig.service.telegram;

import com.snippet.gig.pojo.TelegramResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Slf4j
@Service
public class TelegramService implements ITelegramService {
    @Value("${telegram.bot.token}")
    private String botToken;

    private final RestTemplate restTemplate = new RestTemplate();

    @Async
    @Override
    public void sendMessage(Long chatId, String message) {
        try {
            URI uri = UriComponentsBuilder.fromUriString("https://api.telegram.org/bot{token}/sendMessage")
                    .queryParam("chat_id", "{chatId}")
                    .queryParam("text", "{text}")
                    .encode()
                    .buildAndExpand(botToken, chatId, message)
                    .toUri();
            restTemplate.getForObject(uri, String.class);
        } catch (Exception e) {
            log.warn("Telegram notification failed for chatId {}", chatId);
        }
    }

    @Override
    public TelegramResponse getTelegramResponse() {
        String url = "https://api.telegram.org/bot" + botToken + "/getUpdates";
        RestTemplate restTemplate = new RestTemplate();

        return restTemplate.getForObject(url, TelegramResponse.class);
    }
}
