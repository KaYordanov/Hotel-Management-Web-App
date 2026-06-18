package com.hotel.app.controller;

import com.twilio.http.Response;
import com.twilio.twiml.VoiceResponse;
import com.twilio.twiml.voice.Connect;
import com.twilio.twiml.voice.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.hotel.app.configurations.TwilioProperties.NGROK_URL;

@RestController
@RequestMapping("/api/twilio")
public class TwilioVoiceController {
    @Value("${ngrok.url}")
    String ngrokUrl; // може да има проблем заради "https://"

    @PostMapping(value = "/voice", produces = MediaType.APPLICATION_XML_VALUE) // explain this line
    public String handleIncomingCall() {
        String webSocketUrl = "wss://" + ngrokUrl + "/twilio/stream";

        Stream stream = new Stream.Builder()
                .url(webSocketUrl)
                .build();
        Connect connect = new Connect.Builder()
                .stream(stream)
                .build();

        VoiceResponse response = new VoiceResponse.Builder()
                .connect(connect)
                .build();

        try {
            return response.toXml();
        } catch (Exception e) {
            e.printStackTrace();
            return "<Response><Say>Sorry, an error occurred.</Say></Response>";
        }
    }
}
