package com.webproj.projekatsb.controller;

import com.webproj.projekatsb.model.ProductRequest;
import com.webproj.projekatsb.model.User;
import com.webproj.projekatsb.repository.ProductRequestRepository;
import com.webproj.projekatsb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@RequestMapping("/requests")
public class ProductRequestController {

    private final ProductRequestRepository requestRepository;
    private final UserRepository userRepository;

    @GetMapping("/new")
    public String showRequestForm(Model model) {
        model.addAttribute("request", new ProductRequest());
        return "request-form";
    }

    @PostMapping("/save")
    public String saveRequest(@ModelAttribute ProductRequest request, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        request.setUser(user);
        request.setRequestDate(LocalDateTime.now());
        requestRepository.save(request);
        return "redirect:/?requestSuccess";
    }
}