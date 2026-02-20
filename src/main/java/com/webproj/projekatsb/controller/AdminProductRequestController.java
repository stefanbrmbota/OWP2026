package com.webproj.projekatsb.controller;

import com.webproj.projekatsb.repository.ProductRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class AdminProductRequestController {

    private final ProductRequestRepository requestRepository;

    @GetMapping("/admin/requests")
    public String allRequests(Model model) {
        model.addAttribute("requests", requestRepository.findAll());
        return "admin-requests";
    }
}