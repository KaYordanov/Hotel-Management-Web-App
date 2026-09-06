package com.hotel.app.mapper;

import com.hotel.app.dtos.UserRegistrationRequestDTO;
import com.hotel.app.entities.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {
    public User toEntity(UserRegistrationRequestDTO dto) {
        return new User(
                null,
                dto.username(),
                dto.firstName(),
                dto.lastName(),
                dto.email(),
                dto.password(),
                dto.salary(),
                dto.role()
        );
    }

    public UserRegistrationRequestDTO toDTO(User user) {
        return new UserRegistrationRequestDTO(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPassword(),
                user.getSalary(),
                user.getRole()
        );
    }

    public List<UserRegistrationRequestDTO> toDTOList(List<User> users) {
        return users.stream()
                .map(this::toDTO)
                .toList();
    }
}
