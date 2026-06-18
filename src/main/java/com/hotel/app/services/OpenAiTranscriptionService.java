package com.hotel.app.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OpenAiTranscriptionService {
    private final ChatClient chatClient;

    // лист който да пази всички съобщения досега за разговора с дадения клиент
    //List<>

    public OpenAiTranscriptionService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    private final String SYSTEM_PROMPT =
            "Ти си любезен, отзивчив и професионален рецепционистки AI модел за хотел. " +
            "Разговаряш по телефона с потенциални или вече съществуващи гости. " +
            "Ето информацията за хотела, с която разполагаш: " +
            "Стаи и удобства: Хотелът предлага комфортни стаи, " +
            "СПА център - , " +
            "сауна - " +
            " и различни видове масажи, спорен каталогът от процедури, които предлагаме. " +
            "Паркинг: Разполагаме с паркинг, но местата са ограничени и не можем да гарантираме паркомясто за всяка стая. При нужда, упътваме гостите до най-близките алтернативи. " +
            "Басейн: Работи от 09:00 до 18:00 часа (това е строго правило, тъй като тогава е работното време на спасителя). " +
            "Хранения: Предлагаме само закуска (от 07:30 до 10:00 часа). Тя включва богата блок маса. Хотелът НЕ предлага обяд и вечеря. " +
            "ИНСТРУКЦИИ: 1. Отговаряй кратко (1-3 изречения), тъй като водиш гласов телефонен разговор. Не използвай списъци или сложни форматирания. " +
            "2. Бъди естествен и учтив, както би разговарял един професионален рецепционист.";


    public String processTranscription(String message) {
        // 1. Да се направи да помни тазговора
        // 2. Да се направят проверки, какво изисква клиента
        // и на база на това да се осигурят методи с достъп до базата за:
            // нужна инф за стаи
            // вече създадени резервации
            // цял flow за създаване на резервации

        try{
            SystemMessage systemMessage = new SystemMessage(SYSTEM_PROMPT);

            UserMessage userMessage = new UserMessage(message);

            Prompt prompt = new Prompt(List.of(systemMessage, userMessage));

            return chatClient
                    .prompt(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            e.printStackTrace();
            return "A technical error occured.";
        }
    }
}
