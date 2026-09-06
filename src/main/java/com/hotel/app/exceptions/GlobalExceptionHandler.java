package com.hotel.app.exceptions;

import com.hotel.app.entities.Reservation;
import org.apache.coyote.BadRequestException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    public ModelAndView handleUserNotFound(UserNotFoundException ex) {
        System.out.println(ex.getMessage());

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", "Грешно име или парола!");

        mav.setViewName("login_form");

        return mav;
    }

    @ExceptionHandler(NoAvailableRoomsException.class)
    public ModelAndView handleNoAvailableRooms(NoAvailableRoomsException ex) {
        System.out.println(ex.getMessage());

        ModelAndView mav = new ModelAndView();
        mav.addObject("reservation", new Reservation());

        mav.addObject("errorMessage", "No available rooms for given dates!");

        mav.setViewName("reservation.html");

        return mav;
    }

    @ExceptionHandler(EmailAlreadyExistException.class)
    public ModelAndView handleEmailAlreadyExist(EmailAlreadyExistException ex) {
        System.out.println(ex.getMessage());

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("userDTO", ex.getUserDTO());

        mav.setViewName("registration_form");

        return mav;
    }

    @ExceptionHandler(UsernameAlreadyExistException.class)
    public ModelAndView handleUsernameAlreadyExist(UsernameAlreadyExistException ex) {
        System.out.println(ex.getMessage());

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("userDTO", ex.getUserDTO());

        mav.setViewName("registration_form");

        return mav;
    }

    @ExceptionHandler(BadRequestException.class)
    public ModelAndView handleBadRequest(BadRequestException ex) {
        System.out.println(ex.getMessage());

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());

        mav.setViewName("error");

        return mav;
    }
}
