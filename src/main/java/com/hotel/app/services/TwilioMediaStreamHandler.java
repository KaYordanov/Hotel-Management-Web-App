package com.hotel.app.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hotel.app.exceptions.OpenAiReasoningException;
import com.hotel.app.exceptions.STTGenerationException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Base64;

@Component
public class TwilioMediaStreamHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final GoogleCloudTranscriptionService googleCloudTranscriptionService;
    private final OpenAiTranscriptionService openAiTranscriptionService;


    public TwilioMediaStreamHandler(GoogleCloudTranscriptionService googleCloudTranscriptionService, OpenAiTranscriptionService openAiTranscriptionService) {
        this.googleCloudTranscriptionService = googleCloudTranscriptionService;
        this.openAiTranscriptionService = openAiTranscriptionService;
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        JsonNode jsonNode = objectMapper.readTree(payload);
        String event = jsonNode.get("event").asText();

        switch (event) {
            case "connected":
                System.out.println("WebSocket connected: " + jsonNode);

                break;
            case "start":
                System.out.println("Stream started: " + jsonNode);

                String streamSid = jsonNode.get("start").get("streamSid").asText();

                googleCloudTranscriptionService.startGoogleStream(session.getId(),
                        (transcript) -> {
                    try {
                        String aiAnswer = openAiTranscriptionService.processTranscription(transcript, session.getId());

                        sendAudioResponse(aiAnswer, streamSid, session);

                    } catch (OpenAiReasoningException e) {
                        System.out.println(e.getMessage());
                        String errorMessage = "Sorry, a technical error occurred. Please try calling again.";
                        sendAudioResponse(errorMessage, streamSid, session);
                    }
                },      () -> {
                    String errorMessage = "Sorry, a technical error occurred. Please try calling again.";
                    sendAudioResponse(errorMessage, streamSid, session);
                    }
                );

                break;
            case "media":
                try {
                    googleCloudTranscriptionService.speechToText(jsonNode, session.getId());

                } catch (STTGenerationException e){
                    System.err.println("Error while processing STT: " + e.getMessage());

                    String errorMessage = "Sorry, a technical error occurred. Please try calling again.";
                    sendAudioResponse(errorMessage, jsonNode.get("media").get("streamSid").asText(), session);
                }

                break;
            case "stop":
                System.out.println("Stream stopped: " + jsonNode);
                openAiTranscriptionService.clearSessionHistory(session.getId());
                googleCloudTranscriptionService.closeGoogleStream(session.getId());
                break;
            default:
                System.out.println("Unknown event type: " + event);
        }
    }

    private void sendAudioResponse(String text, String streamSid, WebSocketSession session) {
        try {
            byte[] ttsAudio = googleCloudTranscriptionService.textToSpeech(text);
            String base64Audio = Base64.getEncoder().encodeToString(ttsAudio);

            ObjectNode messageNode = objectMapper.createObjectNode();
            messageNode.put("event", "media");
            messageNode.put("streamSid", streamSid);

            ObjectNode mediaNode = objectMapper.createObjectNode();
            mediaNode.put("payload", base64Audio);

            messageNode.set("media", mediaNode);

            String twilioMessage = objectMapper.writeValueAsString(messageNode);

            if(session.isOpen()) {
                session.sendMessage(new TextMessage(twilioMessage));
            }

        } catch (Exception e) {
            System.err.println("Fatal error trying to send audio to Twilio: " + e.getMessage());

            try {
                googleCloudTranscriptionService.closeGoogleStream(session.getId());

                if (session.isOpen()) {
                    session.close();
                }
            } catch (Exception ex){
                System.err.println("Error while trying to force-close the Twilio session or google stream: " + ex.getMessage());
            }
        }
    }
}
