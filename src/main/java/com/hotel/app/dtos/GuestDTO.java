package com.hotel.app.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record GuestDTO(
        @JsonPropertyDescription("First name of the guest")
        @JsonProperty(required = false)
        String firstName,

        @JsonPropertyDescription("Last/surname of the guest")
        @JsonProperty(required = false)
        String lastName,

        @JsonPropertyDescription("The issuing country or nationality of the guest")
        @JsonProperty(required = false)
        String nationality,

        @JsonPropertyDescription("Date of birth, formatted strictly as YYYY-MM-DD")
        @JsonProperty(required = false)
        String dateOfBirth,

        @JsonPropertyDescription("The date the ID card or passport is issued, formatted strictly as YYYY-MM-DD")
        @JsonProperty(required = false)
        String issueDate,

        @JsonPropertyDescription("The date of expiration of the ID card or passport, formatted strictly as YYYY-MM-DD")
        @JsonProperty(required = false)
        String expirationDate
){}
