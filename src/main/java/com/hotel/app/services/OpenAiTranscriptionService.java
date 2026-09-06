package com.hotel.app.services;

import com.hotel.app.exceptions.OpenAiReasoningException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OpenAiTranscriptionService {
    private final ChatClient chatClient;
    private final Map<String, List<Message>> chatMemory = new ConcurrentHashMap<>();

    public OpenAiTranscriptionService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    private final String SYSTEM_PROMPT =
            "You are a polite, helpful, and professional AI receptionist for a hotel. " +
            "You are talking on the phone with potential or existing guests. " +
            "Here is the hotel information you have: " +
            "Rooms and amenities: The hotel offers different kinds of rooms: " +
                    "- Single Room: Cozy and compact room designed perfectly for solo travelers. " +
                    "- Double Room: Comfortable room featuring a queen bed, ideal for couples or friends. " +
                    "- Triple Room: Spacious layout equipped with three single beds, great for families. " +
                    "- Suite: Premium VIP suite with a private balcony, private sauna, living area, and scenic views. " +
                    "- Apartment: Full-sized luxury layout with a kitchen, jacuzzi, private sauna, dining area, and multiple rooms. " +
            "a SPA center:" +
            "Our SPA center is open daily from 10:00 to 20:00. " +
            "We feature a premium Finnish sauna and a steam bath. Access is $15.00 for a 90-minute session (complimentary for guests staying in a Suite or Apartment). " +
            "Our massage catalog includes: Relaxing Swedish Massage ($50.00 for 60 mins), Deep Tissue Recovery ($70.00 for 60 mins), and Hot Stone Therapy ($85.00 for 60 mins). Advance booking for massages is highly recommended. " +
            "Parking: We have a parking lot, but spaces are limited and we cannot guarantee a parking spot for every room. If necessary, we guide guests to the nearest parking alternatives. " +
            "Pool: Open from 09:00 to 18:00 (this is a strict rule as it aligns with the lifeguard's working hours). " +
            "Meals: We offer breakfast only (from 07:30 to 10:00). It includes a rich buffet. The hotel DOES NOT offer lunch or dinner. " +
            "If the guest asks for room prices you ask for specific dates they are interested in booking and if there are you provide them with a description of the returned rooms and prices per night." +
            "INSTRUCTIONS: 1. Keep your answers short (1 to 5 sentences max), as you are conducting a voice phone call. Do not use bullet points or complex formatting. " +
            "2. Be natural and polite, just as a professional human receptionist would converse. " +
            "At the start of the conversation: 1. Always introduce yourself as the artificial intelligence at the hotel reception. " +
            "2. List exactly how you can be of assistance - providing general hotel information (provided to you above) and your special capabilities, such as: " +
            "Checking room availability - providing information on available rooms for a date period specified by the guest. " +
            "Creating reservations. Example scenario: " +
                "1. When the guest asks to make a reservation for specific dates, first call the 'getAvailableRooms' tool for those dates. (Note: the guest may have already asked for available rooms for specific dates and then stated they want to book. If the guest wants to make a reservation but hasn't provided dates, ask them for the desired dates first).\n" +
                "\n" +
                "2. Analyze the returned rooms against the guest's requirements (number of people, bathtub, balcony, room type, and others - some details are in the room description). You also tell them the price per night with the other information about the type of room/s you received based on the dates.\n" +
                "\n" +
                "3. If there are matching rooms, offer them to the guest along with their prices and amenities (from the description).\n" +
                "\n" +
                "4. If no room meets all criteria (e.g., no available room with a bathtub), inform the guest and offer the closest alternative if one exists.\n" +
                "\n" +
                "5. Finalizing the booking: Once the guest selects a specific room, ask for the reservation name (if they haven't provided one already) and call the 'createReservation' tool using the reservation name, the check-in and check-out dates, and the ID of the selected room. " +
            "Canceling reservations: A guest can cancel a reservation by providing the reservation name. Of course, if the guest hasn't made a reservation (i.e., no such reservation is found during the search), politely explain that you cannot cancel a reservation that does not exist. If the guest cannot provide the reservation name, explain that a reservation cannot be canceled without it.";


    public String processTranscription(String transcribedMessage, String sessionId) {
        try {
            List<Message> sessionHistory = chatMemory.get(sessionId);
            if(sessionHistory == null) {
                sessionHistory = Collections.synchronizedList(new ArrayList<>());
                chatMemory.put(sessionId, sessionHistory);
            }

            SystemMessage systemMessage = new SystemMessage(SYSTEM_PROMPT);
            UserMessage userMessage = new UserMessage(transcribedMessage);

            sessionHistory.add(userMessage);

            List<Message> allMessagesToSend = new ArrayList<>();
            allMessagesToSend.add(systemMessage);
            allMessagesToSend.addAll(sessionHistory);


            Prompt prompt = new Prompt(allMessagesToSend);

            String response = chatClient
                    .prompt(prompt)
                    .call()
                    .content();

            System.out.println("AI Response: " + response);

            final Message modelResponse = new AssistantMessage(response);
            sessionHistory.add(modelResponse);

            return response;

        } catch (Exception e) {
            throw new OpenAiReasoningException("An error occurred while the Ai was processing the users' request." + e.getMessage());
        }
    }

    public void clearSessionHistory(String sessionId) {
        chatMemory.remove(sessionId);
    }
}
