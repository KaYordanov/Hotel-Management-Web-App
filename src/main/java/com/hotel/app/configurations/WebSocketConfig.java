package com.hotel.app.configurations;

import com.hotel.app.services.TwilioMediaStreamHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final TwilioMediaStreamHandler twilioMediaStreamHandler;

    public WebSocketConfig(TwilioMediaStreamHandler twilioMediaStreamHandler) {
        this.twilioMediaStreamHandler = twilioMediaStreamHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(twilioMediaStreamHandler, "/twilio/stream") // такъв ли пе ми е path-a "/twilio/stream" ?????
                .setAllowedOrigins("*"); // ВАЖНО: Позволяваме връзки отвсякъде, за да не ни блокира ngrok
    }
}
