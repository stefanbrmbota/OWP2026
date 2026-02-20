package com.webproj.projekatsb.controller;

import com.webproj.projekatsb.model.User;
import com.webproj.projekatsb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile")
public class ProfileController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;


    @GetMapping
    public String profile(Model model, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow();
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(@RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String email,
                                @RequestParam(required = false) String birthDate,
                                Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow();

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);

        if (birthDate != null && !birthDate.isEmpty()) {
            user.setBirthDate(java.time.LocalDate.parse(birthDate));
        }

        userRepository.save(user);

        return "redirect:/profile?success";
    }

    @GetMapping("/change-password")
    public String changePasswordPage() {
        return "change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Authentication authentication) {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow();

        // Provera stare lozinke
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return "redirect:/profile/change-password?error";
        }

        // Provera da li se nove lozinke poklapaju
        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/profile/change-password?error";
        }

        // Čuvanje nove lozinke
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return "redirect:/profile/change-password?success";
    }

}
