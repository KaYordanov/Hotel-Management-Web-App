package com.hotel.app.exceptions;

public class NoAvailableRoomsException extends RuntimeException{
    public NoAvailableRoomsException(String message) {
        super(message);
    }
}
