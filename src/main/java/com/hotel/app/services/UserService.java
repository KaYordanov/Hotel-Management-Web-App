package com.hotel.app.services;

import com.hotel.app.dtos.UserRegistrationRequestDTO;
import com.hotel.app.entities.User;
import com.hotel.app.exceptions.EmailAlreadyExistException;
import com.hotel.app.exceptions.UserNotFoundException;
import com.hotel.app.exceptions.UsernameAlreadyExistException;
import com.hotel.app.mapper.UserMapper;
import com.hotel.app.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }
    public void registerNewUser(UserRegistrationRequestDTO dto) {
        if (userRepository.existsByUsername(dto.username())) {
            throw new UsernameAlreadyExistException("Username '" + dto.username() + "' already exists", dto);
        }
        if (userRepository.existsByEmail(dto.email())) {
            throw new EmailAlreadyExistException("Email '" + dto.email() + "' already in use!", dto);
        }

        User newUser = userMapper.toEntity(dto);

        String encodedPassword = passwordEncoder.encode(dto.password());
        newUser.setPassword(encodedPassword);

        userRepository.save(newUser);
    }

    public User getUserByUsername(String name){
        User user = userRepository.findByUsername(name)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + name));

        return user;
    }

    @Transactional
    public void updateUser(UserRegistrationRequestDTO userDTO, String username) {
        User existingUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));

        existingUser.setUsername(userDTO.username());
        existingUser.setFirstName(userDTO.firstName());
        existingUser.setLastName(userDTO.lastName());
        existingUser.setEmail(userDTO.email());
        existingUser.setSalary(userDTO.salary());
        existingUser.setRole(userDTO.role());

        if (userDTO.password() != null && !userDTO.password().trim().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(userDTO.password());
            existingUser.setPassword(encodedPassword);
        }

        userRepository.save(existingUser);
    }

    public List<UserRegistrationRequestDTO> getAllUsers() {
        List<User> users = userRepository.findAll();

        return userMapper.toDTOList(users);
    }

    @Transactional
    public void deleteUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));

        userRepository.delete(user);
    }
}
