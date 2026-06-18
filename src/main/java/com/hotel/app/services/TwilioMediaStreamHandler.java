package com.hotel.app.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.gax.rpc.ApiStreamObserver;
import com.google.cloud.speech.v1.*;
import com.google.protobuf.ByteString;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TwilioMediaStreamHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SpeechClient speechClient;
    private final OpenAiTranscriptionService openAiTranscriptionService;

    private final Map<String, ApiStreamObserver<StreamingRecognizeRequest>> googleStreams = new ConcurrentHashMap<>();

    public TwilioMediaStreamHandler(SpeechClient speechClient, OpenAiTranscriptionService openAiTranscriptionService) {
        this.speechClient = speechClient;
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
                startGoogleStream(session.getId());

                break;
            case "media":
                String base64Audio = jsonNode.get("media").get("payload").asText();
                byte[] audioBytes = Base64.getDecoder().decode(base64Audio);

                ApiStreamObserver<StreamingRecognizeRequest> googleStream = googleStreams.get(session.getId());

                if(googleStream != null){
                    StreamingRecognizeRequest request = StreamingRecognizeRequest.newBuilder()
                            .setAudioContent(ByteString.copyFrom(audioBytes))
                            .build();
                    googleStream.onNext(request);
                }
                System.out.println("Received this much audio bites: " + audioBytes.length);

                break;
            case "stop":
                System.out.println("Stream stopped: " + jsonNode);
                closeGoogleStream(session.getId());
                break;
            default:
                System.out.println("Unknown event type: " + event);
        }
    }

    private void startGoogleStream(String sessionId) {
        ApiStreamObserver<StreamingRecognizeResponse> responseObserver = new ApiStreamObserver<>() {
            @Override
            public void onNext(StreamingRecognizeResponse response) {
                if (!response.getResultsList().isEmpty()) {
                    StreamingRecognitionResult result = response.getResultsList().get(0);
                    String transcript = result.getAlternatives(0).getTranscript();

                    if (result.getIsFinal()) {
                        System.out.println("КЛИЕНТЪТ КАЗА (КРАЙНО): " + transcript);
                        // TODO: Тук ще изпратим "transcript" към OpenAI!
                        openAiTranscriptionService.processTranscription(transcript);
                    } else {
                        // Опционално: показване на междинните резултати в конзолата
                        System.out.println("Междинно: " + transcript);
                    }
                }
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Error in Google Speech stream: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Google Speech stream completed");
            }
        };

        // 2. Създаваме заявката (постоянната връзка)
        ApiStreamObserver<StreamingRecognizeRequest> requestObserver =
                speechClient.streamingRecognizeCallable().bidiStreamingCall(responseObserver);

        // 3. Изпращаме конфигурацията (Това ЗАДЪЛЖИТЕЛНО е първото съобщение!)
        RecognitionConfig recognitionConfig = RecognitionConfig.newBuilder()
                .setEncoding(RecognitionConfig.AudioEncoding.MULAW)
                .setSampleRateHertz(8000)
                .setLanguageCode("bg-BG")
                .addAlternativeLanguageCodes("en-US")
                .build();

        StreamingRecognitionConfig streamingConfig = StreamingRecognitionConfig.newBuilder()
                .setConfig(recognitionConfig)
                .setInterimResults(true) // Искаме да получаваме текст, докато човекът още говори
                .build();

        requestObserver.onNext(StreamingRecognizeRequest.newBuilder().setStreamingConfig(streamingConfig).build());

        // 4. Запазваме отворената връзка в Map-а, за да я ползваме при "media" събития
        googleStreams.put(sessionId, requestObserver);
    }

    private void closeGoogleStream(String sessionId) {
        ApiStreamObserver<StreamingRecognizeRequest> stream = googleStreams.remove(sessionId);
        if (stream != null) {
            stream.onCompleted(); // Казваме на Google, че няма повече аудио
        }
    }

    @PreDestroy
    public void cleanup() {
        if (speechClient != null) {
            speechClient.close();
        }
    }
}
