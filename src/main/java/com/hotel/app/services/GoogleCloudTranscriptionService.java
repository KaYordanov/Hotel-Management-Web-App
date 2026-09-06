package com.hotel.app.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.api.gax.rpc.ApiStreamObserver;
import com.google.cloud.speech.v1.*;
import com.google.cloud.texttospeech.v1.*;
import com.google.protobuf.ByteString;
import com.hotel.app.exceptions.STTGenerationException;
import com.hotel.app.exceptions.TTSGenerationException;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

@Service
public class GoogleCloudTranscriptionService {

    private final SpeechClient speechClient;
    private final TextToSpeechClient textToSpeechClient;

    private final Map<String, ApiStreamObserver<StreamingRecognizeRequest>> googleStreams = new ConcurrentHashMap<>();

    public GoogleCloudTranscriptionService(SpeechClient speechClient, TextToSpeechClient textToSpeechClient) {
        this.speechClient = speechClient;
        this.textToSpeechClient = textToSpeechClient;
    }

    public void startGoogleStream(String sessionId, Consumer<String> onTranscriptionReceived, Runnable onErrorCallback) {
        ApiStreamObserver<StreamingRecognizeResponse> responseObserver = new ApiStreamObserver<>() {

            @Override
            public void onNext(StreamingRecognizeResponse transcribedText) {
                if (!transcribedText.getResultsList().isEmpty()) {
                    StreamingRecognitionResult result = transcribedText.getResultsList().get(0);
                    String transcript = result.getAlternatives(0).getTranscript();

                    if (result.getIsFinal()) {
                        System.out.println("Final Client message: " + transcript);

                        onTranscriptionReceived.accept(transcript);
                    }
                }
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Error in Google Speech stream: " + t.getMessage());

                if (onErrorCallback != null) {
                    onErrorCallback.run();
                }
            }

            @Override
            public void onCompleted() {
                System.out.println("Google Speech stream completed");
            }
        };

        ApiStreamObserver<StreamingRecognizeRequest> requestObserver =
                speechClient.streamingRecognizeCallable().bidiStreamingCall(responseObserver);

        RecognitionConfig recognitionConfig = RecognitionConfig.newBuilder()
                .setEncoding(RecognitionConfig.AudioEncoding.MULAW)
                .setSampleRateHertz(8000)
                .setLanguageCode("bg-BG")
                .addAlternativeLanguageCodes("en-US")
                .build();

        StreamingRecognitionConfig streamingConfig = StreamingRecognitionConfig.newBuilder()
                .setConfig(recognitionConfig)
                .setInterimResults(true)
                .build();

        requestObserver.onNext(StreamingRecognizeRequest
                .newBuilder()
                .setStreamingConfig(streamingConfig)
                .build());

        googleStreams.put(sessionId, requestObserver);
    }

    public void speechToText(JsonNode jsonNode, String sessionId) {
        String base64Audio = jsonNode.get("media").get("payload").asText();

        byte[] audioBytes = Base64.getDecoder().decode(base64Audio);

        ApiStreamObserver<StreamingRecognizeRequest> googleStream = googleStreams.get(sessionId);

        if(googleStream != null){
            StreamingRecognizeRequest request = StreamingRecognizeRequest.newBuilder()
                    .setAudioContent(ByteString.copyFrom(audioBytes))
                    .build();

            googleStream.onNext(request);
        } else {
            throw new STTGenerationException("There was a problem with the Google stream for this session: " + sessionId);
        }
    }

    public byte[] textToSpeech(String text){
        try {
            SynthesisInput input = SynthesisInput.newBuilder().setText(text).build();

            String languageCode;
            String voiceName;

            if (text.matches(".*[а-яА-Я].*")) {
                languageCode = "bg-BG";
                voiceName = "bg-BG-Standard-A";
            } else {
                languageCode = "en-US";
                voiceName = "en-US-Neural2-F";
            }

            VoiceSelectionParams voice = VoiceSelectionParams.newBuilder()
                    .setLanguageCode(languageCode)
                    .setName(voiceName)
                    .build();

            AudioConfig audioConfig = AudioConfig.newBuilder()
                    .setAudioEncoding(AudioEncoding.MULAW)
                    .setSampleRateHertz(8000)
                    .build();

            SynthesizeSpeechResponse response = textToSpeechClient.synthesizeSpeech(input, voice, audioConfig);

            return response.getAudioContent().toByteArray();

        } catch (Exception e) {
            throw new TTSGenerationException("Error generating audio for Google TTS: " + e.getMessage());
        }
    }

    public void closeGoogleStream(String sessionId) {
        ApiStreamObserver<StreamingRecognizeRequest> stream = googleStreams.remove(sessionId);
        if (stream != null) {
            stream.onCompleted();
        }
    }

    @PreDestroy
    private void cleanup() {
        if (speechClient != null) {
            speechClient.close();
        }

        if (textToSpeechClient != null) {
            textToSpeechClient.close();
        }
    }
}
