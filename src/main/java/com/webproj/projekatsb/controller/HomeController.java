package com.webproj.projekatsb.controller;

import com.webproj.projekatsb.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductRepository productRepository;

    @GetMapping("/")
    public String home(Model model) {
        long productCount = productRepository.count();
        BigDecimal totalValue = productRepository.totalStockValue();

        if (totalValue == null) {
            totalValue = BigDecimal.ZERO;
        }

        model.addAttribute("productCount", productCount);
        model.addAttribute("totalValue", totalValue);

        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
