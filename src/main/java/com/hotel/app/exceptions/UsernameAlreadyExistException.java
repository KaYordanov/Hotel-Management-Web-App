package com.hotel.app.exceptions;

import com.hotel.app.dtos.UserRegistrationRequestDTO;

public class UsernameAlreadyExistException extends RuntimeException {
    private final UserRegistrationRequestDTO userDTO;

    public UsernameAlreadyExistException(String message, UserRegistrationRequestDTO userDTO) {
        super(message);
        this.userDTO = userDTO;
    }

    public UserRegistrationRequestDTO getUserDTO() {
        return userDTO;
    }
}
