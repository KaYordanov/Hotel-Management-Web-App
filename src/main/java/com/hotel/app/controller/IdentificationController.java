package com.hotel.app.controller;

import com.hotel.app.dtos.GuestDTO;
import com.hotel.app.dtos.ImageDTO;
import com.hotel.app.services.OpenAiVisionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class IdentificationController {
    private final OpenAiVisionService openAiVisionService;

    public IdentificationController(OpenAiVisionService openAiVisionService) {
        this.openAiVisionService = openAiVisionService;
    }

    @PostMapping("/scan-passport")
    @PreAuthorize("hasAnyRole('ROLE_RECEPTIONIST', 'ROLE_MANAGER')")
    public ResponseEntity<GuestDTO> checkIn(@RequestBody ImageDTO imageDTO){
        GuestDTO guestDTO = openAiVisionService.extractPassportData(imageDTO);

        return ResponseEntity.ok(guestDTO);
    }
}
