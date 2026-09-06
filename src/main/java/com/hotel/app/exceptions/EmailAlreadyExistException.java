package com.hotel.app.exceptions;

import com.hotel.app.dtos.UserRegistrationRequestDTO;

public class EmailAlreadyExistException extends RuntimeException {
    /*
    Ако просто върнем registration_html НО мениджърът ще изгуби абсолютно всички данни,
    които току-що е попълнил (име, фамилия, парола, заплата)! Той ще трябва да въвежда всичко отначало.

    Затова пазим DTO-то, за да не се изгубят данните на потребителя.
    Подадаваме самото DTO вътре в самата грешка (Exception-а)! Така Сървисът ще "хвърли"
    грешката заедно с въведените данни, а Глобалният хендлър ще я "хване", ще извади
    данните от нея и ще ги върне обратно на формата.
     */

    private final UserRegistrationRequestDTO userDTO;

    public EmailAlreadyExistException (String message, UserRegistrationRequestDTO userDTO) {
        super(message);
        this.userDTO = userDTO;
    }

    public UserRegistrationRequestDTO getUserDTO() {
        return userDTO;
    }
}
