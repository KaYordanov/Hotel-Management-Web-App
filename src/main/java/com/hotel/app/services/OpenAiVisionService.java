package com.hotel.app.services;

import com.hotel.app.dtos.GuestDTO;
import com.hotel.app.dtos.ImageDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class OpenAiVisionService {
    private final ChatClient chatClient;

    public OpenAiVisionService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public GuestDTO extractPassportData(ImageDTO imageDTO){
        String base64Image = imageDTO.getImage();

        if(base64Image == null || base64Image.isEmpty()){
            throw new IllegalArgumentException("Image data is missing");
        }

        System.out.println("Успешно получена снимка с дължина: " + base64Image.length() + " символа");

        if(base64Image.contains(",")){
            base64Image = base64Image.split(",")[1];
        }

        byte[] imageBytes = Base64.getDecoder().decode(base64Image);
        GuestDTO guestDTO = sendToOpenAI(imageBytes, chatClient);

        return guestDTO;
    }

    private GuestDTO sendToOpenAI(byte[] imageBytes, ChatClient chatClient){
        ByteArrayResource resource = new ByteArrayResource(imageBytes);

        Media media = new Media(
                MimeTypeUtils.IMAGE_JPEG,
                resource
        );

        BeanOutputConverter<GuestDTO> converter = new BeanOutputConverter<>(GuestDTO.class);

        String systemText = """
                You are expert data extraction system for a hotel management system.
                You read passports and ID cards to extract guest info.
                You support different language.
                If any of the data is unreadable or missing, leave the fields null.
                Return ONLY json format:
                """ + converter.getFormat();

        SystemMessage systemMessage = new SystemMessage(systemText);

        UserMessage userMessage = UserMessage
                .builder()
                .text("Extract data from guest passport/ID card image")
                .media(media)
                .build();

        Prompt prompt = new Prompt(List.of(userMessage, systemMessage));

        String responseJson = chatClient
                .prompt(prompt)
                .call()
                .content();


        // Delete later !!!!
        System.out.println("OpenAI response:");
        System.out.println(responseJson);

        /*
        GuestDTO response = chatClient
                .prompt(prompt)
                .call()
                .entity(GuestDTO.class);

         */

        GuestDTO response = converter.convert(responseJson);

        return response;
    }
}
