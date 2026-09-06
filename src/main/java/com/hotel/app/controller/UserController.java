package com.hotel.app.controller;

import com.hotel.app.dtos.UserRegistrationRequestDTO;
import com.hotel.app.entities.User;
import com.hotel.app.mapper.UserMapper;
import com.hotel.app.services.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ROLE_MANAGER')")
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public String getAllUsers(Model model) {
        List<UserRegistrationRequestDTO> users = userService.getAllUsers();

        model.addAttribute("users", users);

        return "users";
    }

    @GetMapping("/register")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("userDTO")) {
            model.addAttribute("userDTO", new UserRegistrationRequestDTO(null, null, null, null, null, null, null));
        }
        model.addAttribute("isEditMode", false);

        return "registration_form";
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public String registerUser(@ModelAttribute("userDTO") UserRegistrationRequestDTO userDTO, RedirectAttributes redirectAttributes) {
        userService.registerNewUser(userDTO);

        redirectAttributes.addAttribute("successMessage", "Employee account created successfully!");

        return "home_page";
    }

    @GetMapping("/edit")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public String showEditForm(Model model, Principal principal) {
        User user = userService.getUserByUsername(principal.getName());

        UserRegistrationRequestDTO userDTO = userMapper.toDTO(user);

        model.addAttribute("userDTO", userDTO);
        model.addAttribute("isEditMode", true);

        return "registration_form";
    }

    @GetMapping("/edit/{username}")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public String showEditForm(@PathVariable String username, Model model) {
        User user = userService.getUserByUsername(username);

        UserRegistrationRequestDTO userDTO = userMapper.toDTO(user);

        model.addAttribute("userDTO", userDTO);
        model.addAttribute("username", username);

        return "profile_edit_form";
    }

    @PostMapping("/edit")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public String editPersonalProfile(@ModelAttribute("userDTO") UserRegistrationRequestDTO userDTO, Principal principal, RedirectAttributes redirectAttributes) {
        userService.updateUser(userDTO, principal.getName());

        redirectAttributes.addFlashAttribute("successMessage", "Employee account updated successfully!");

        return "redirect:/users/";
    }

    @PostMapping("/edit/{username}")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public String editEmployeeProfile(@ModelAttribute("userDTO") UserRegistrationRequestDTO userDTO, @PathVariable String username, RedirectAttributes redirectAttributes) {
        userService.updateUser(userDTO, username);

        redirectAttributes.addFlashAttribute("successMessage", "Employee account updated successfully!");

        return "redirect:/users/";
    }

    @PostMapping("/delete/{username}")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public String deleteUser(@PathVariable String username) {
        userService.deleteUserByUsername(username);

        return "redirect:/users/";
    }
}
