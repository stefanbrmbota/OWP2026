package com.webproj.projekatsb.controller;

import com.webproj.projekatsb.model.*;
import com.webproj.projekatsb.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @GetMapping("/buy/{id}")
    public String showBuyForm(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id).orElseThrow();
        model.addAttribute("product", product);
        return "buy-product";
    }

    @PostMapping("/buy")
    public String buyProduct(@RequestParam Long productId,
                             @RequestParam int quantity,
                             Authentication authentication,
                             Model model) {

        Product product = productRepository.findById(productId).orElseThrow();

        if (quantity <= 0) {
            model.addAttribute("error", "Količina mora biti veća od 0");
            model.addAttribute("product", product);
            return "buy-product";
        }

        if (product.getStock() < quantity) {
            model.addAttribute("error", "Nema dovoljno proizvoda na lageru");
            model.addAttribute("product", product);
            return "buy-product";
        }

        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();

        Order order = new Order();
        order.setProduct(product);
        order.setUser(user);
        order.setQuantity(quantity);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setStatus(Order.Status.CREATED);

        product.setStock(product.getStock() - quantity);

        orderRepository.save(order);
        productRepository.save(product);

        return "redirect:/orders/my";
    }

    @GetMapping("/my")
    public String myOrders(Authentication authentication, Model model) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();

        List<Order> orders = orderRepository.findByUser(user);

        for (Order order : orders) {
            boolean canCancel =
                    order.getStatus() == Order.Status.CREATED &&
                            order.getOrderDate().plusHours(1).isAfter(LocalDateTime.now());
            order.setCanCancel(canCancel);
        }

        model.addAttribute("orders", orders);
        return "my-orders";
    }

    @PostMapping("/cancel/{id}")
    public String cancelOrder(@PathVariable Long id,
                              @RequestParam String reason,
                              Authentication authentication) {

        Order order = orderRepository.findById(id).orElseThrow();

        if (!order.getUser().getUsername().equals(authentication.getName())) {
            return "redirect:/orders/my?error";
        }

        if (order.getStatus() == Order.Status.CANCELED) {
            return "redirect:/orders/my?error";
        }

        if (order.getOrderDate().plusHours(1).isBefore(LocalDateTime.now())) {
            return "redirect:/orders/my?error";
        }

        Product product = order.getProduct();
        product.setStock(product.getStock() + order.getQuantity());
        productRepository.save(product);

        order.setStatus(Order.Status.CANCELED);
        order.setCancelReason(reason);
        orderRepository.save(order);

        return "redirect:/orders/my?success";
    }
}