package com.webproj.projekatsb.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    @NotBlank(message = "Naziv je obavezan")
    private String name;

    @Min(value = 0, message = "Količina ne može biti negativna")
    private int quantity;

    @Column(length = 1000)
    private String description;

    @DecimalMin(value = "0.01", message = "Cena mora biti veća od 0")
    private BigDecimal price;

    @Min(value = 0, message = "Stanje na lageru ne može biti negativno")
    private Integer stock;

    private String imageUrl;

    @Min(value = 0, message = "Popust ne može biti negativan")
    @Max(value = 100, message = "Popust ne može biti veći od 100%")
    private Integer discountPercent;

    @ManyToOne
    private Factory factory;

    @Transient
    public BigDecimal getDiscountPrice() {
        if (discountPercent == null || discountPercent == 0) {
            return null;
        }
        BigDecimal discount = price.multiply(BigDecimal.valueOf(discountPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return price.subtract(discount);
    }
}