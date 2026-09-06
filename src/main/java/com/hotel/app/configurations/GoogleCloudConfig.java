package com.hotel.app.configurations;

import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.texttospeech.v1.TextToSpeechClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GoogleCloudConfig {
    @Bean
    public SpeechClient speechClient() throws Exception {
        return SpeechClient.create();
    }
    @Bean
    public TextToSpeechClient textToSpeechClient() throws Exception {
        return TextToSpeechClient.create();
    }
}
