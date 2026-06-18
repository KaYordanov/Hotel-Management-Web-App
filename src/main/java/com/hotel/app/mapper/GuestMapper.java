package com.hotel.app.mapper;

import com.hotel.app.entities.Guest;
import com.hotel.app.dtos.GuestDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class GuestMapper {
    public Guest toEntity(GuestDTO dto){
        if(dto == null){
            return null;
        }

        Guest guest = new Guest();

        guest.setFirstName(dto.firstName());
        guest.setLastName(dto.lastName());
        guest.setNationality(dto.nationality());
        guest.setDateOfBirth(parseDate(dto.dateOfBirth()));
        guest.setIssueDate(parseDate(dto.issueDate()));
        guest.setExpirationDate(parseDate(dto.expirationDate()));

        return guest;
    }

    private LocalDate parseDate(String dateStr){
        if(dateStr == null || dateStr.trim().isEmpty()){
            return null;
        }

        try {
            return LocalDate.parse(dateStr);
        } catch (Exception e) {
            System.out.println("Invalid date format: " + dateStr + ". Expected format is YYYY-MM-DD.");
            return null;
        }
    }
}
