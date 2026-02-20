package com.webproj.projekatsb.controller;

import com.webproj.projekatsb.model.Product;
import com.webproj.projekatsb.repository.ProductRepository;
import com.webproj.projekatsb.repository.FactoryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final FactoryRepository factoryRepository;

    @GetMapping
    public String listProducts(@RequestParam(required = false) String name,
                               @RequestParam(required = false) String code,
                               @RequestParam(required = false) String factory,
                               @RequestParam(required = false) BigDecimal minPrice,
                               @RequestParam(required = false) BigDecimal maxPrice,
                               @RequestParam(required = false) Integer stock,
                               Model model) {

        List<Product> products = productRepository.findAll();

        if (name != null && !name.isBlank()) {
            products = products.stream()
                    .filter(p -> p.getName() != null && p.getName().toLowerCase().contains(name.toLowerCase()))
                    .toList();
        }

        if (code != null && !code.isBlank()) {
            products = products.stream()
                    .filter(p -> p.getCode() != null && p.getCode().toLowerCase().contains(code.toLowerCase()))
                    .toList();
        }

        if (factory != null && !factory.isBlank()) {
            products = products.stream()
                    .filter(p -> p.getFactory() != null &&
                            p.getFactory().getName().toLowerCase().contains(factory.toLowerCase()))
                    .toList();
        }

        if (minPrice != null) {
            products = products.stream()
                    .filter(p -> p.getPrice().compareTo(minPrice) >= 0)
                    .toList();
        }

        if (maxPrice != null) {
            products = products.stream()
                    .filter(p -> p.getPrice().compareTo(maxPrice) <= 0)
                    .toList();
        }

        if (stock != null) {
            products = products.stream()
                    .filter(p -> p.getStock() != null && p.getStock() >= stock)
                    .toList();
        }

        products = products.stream()
                .sorted(Comparator.comparing(
                        (Product p) -> p.getDiscountPercent() == null ? 0 : p.getDiscountPercent()
                ).reversed())
                .toList();

        model.addAttribute("products", products);
        return "products";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("factories", factoryRepository.findAll());
        return "product-form";
    }

    @PostMapping("/save")
    public String saveProduct(@Valid @ModelAttribute Product product,
                              BindingResult result,
                              @RequestParam(required = false) Long factoryId,
                              Model model) {

        if (factoryId != null) {
            product.setFactory(factoryRepository.findById(factoryId).orElse(null));
        } else {
            product.setFactory(null);
        }

        if (result.hasErrors()) {
            model.addAttribute("factories", factoryRepository.findAll());
            return "product-form";
        }

        productRepository.save(product);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id).orElseThrow();
        model.addAttribute("product", product);
        model.addAttribute("factories", factoryRepository.findAll());
        return "product-form";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return "redirect:/products";
    }
}