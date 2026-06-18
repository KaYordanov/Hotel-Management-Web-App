package com.hotel.app.services;

import com.hotel.app.dtos.GuestDTO;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class PassportProcessingService {
    private final CameraService cameraService;
    private final OpenAiVisionService openAiVisionService;
    private final ReservationService reservationService;
    private final GuestService guestService;

    public PassportProcessingService(CameraService cameraService, OpenAiVisionService openAiVisionService, ReservationService reservationService, GuestService guestService) {
        this.cameraService = cameraService;
        this.openAiVisionService = openAiVisionService;
        this.reservationService = reservationService;
        this.guestService = guestService;
    }


    public void processPassport(Long reservationId){
        //GuestDTO dto = openAiVisionService.extractPassportData(image);

        return ;
    }

    // използване на камера сървис
    // използване на OpenAi сървис
    // Guest service да превърне вече в Guest Entity (вземане на резервация от базата на база id-то и запазване като ги обвързваме чрез id-то на guest)

}
