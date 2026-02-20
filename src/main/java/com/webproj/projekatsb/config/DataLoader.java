package com.webproj.projekatsb.config;

import com.webproj.projekatsb.model.*;
import com.webproj.projekatsb.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FactoryRepository factoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {

        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setEmail("admin@shop.com");
            admin.setFirstName("Admin");
            admin.setLastName("Admin");
            admin.setBirthDate(LocalDate.of(1990, 1, 1));
            admin.setRegistrationDate(LocalDateTime.now());
            userRepository.save(admin);
        }

        if (userRepository.findByUsername("random").isEmpty()) {
            User user = new User();
            user.setUsername("random");
            user.setPassword(passwordEncoder.encode("random123"));
            user.setRole(Role.CUSTOMER);
            user.setEmail("random@shop.com");
            user.setFirstName("Random");
            user.setLastName("User");
            user.setBirthDate(LocalDate.of(2000, 1, 1));
            user.setRegistrationDate(LocalDateTime.now());
            userRepository.save(user);
        }

        if (factoryRepository.count() == 0) {
            Factory f1 = new Factory();
            f1.setName("Nestle");
            f1.setPib("111111");
            factoryRepository.save(f1);

            Factory f2 = new Factory();
            f2.setName("Milka");
            f2.setPib("222222");
            factoryRepository.save(f2);

            Factory f3 = new Factory();
            f3.setName("Ferrero");
            f3.setPib("333333");
            factoryRepository.save(f3);
        }

        if (productRepository.count() == 0) {
            List<Factory> factories = factoryRepository.findAll();

            for (int i = 1; i <= 10; i++) {
                Product p = new Product();
                p.setCode("P" + i);
                p.setName("Chocolate " + i);
                p.setDescription("Test chocolate number " + i);
                p.setPrice(BigDecimal.valueOf(2 + i));
                p.setQuantity(10 + i);
                p.setStock(20 + i);
                p.setImageUrl("https://picsum.photos/200?random=" + i);
                p.setFactory(factories.get(i % factories.size()));

                if (i % 2 == 0) {
                    p.setDiscountPercent(10 * (i % 3 + 1));
                }

                productRepository.save(p);
            }
        }
    }
}