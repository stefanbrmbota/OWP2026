package com.webproj.projekatsb.controller;

import com.webproj.projekatsb.model.Role;
import com.webproj.projekatsb.model.User;
import com.webproj.projekatsb.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                               BindingResult result,
                               @RequestParam String confirmPassword,
                               Model model) {

        // Ako osnovna validacija padne
        if (result.hasErrors()) {
            return "register";
        }

        // Provera poklapanja lozinki
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Lozinke se ne poklapaju");
            return "register";
        }

        // Provera da li username već postoji
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "Korisničko ime već postoji");
            return "register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.CUSTOMER);
        user.setRegistrationDate(LocalDateTime.now());

        userRepository.save(user);

        return "redirect:/login";
    }
}