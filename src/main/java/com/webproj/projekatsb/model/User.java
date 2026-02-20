package com.webproj.projekatsb.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Korisničko ime je obavezno")
    @Size(min = 3, max = 20, message = "Korisničko ime mora imati 3–20 karaktera")
    private String username;

    @NotBlank(message = "Lozinka je obavezna")
    @Size(min = 5, message = "Lozinka mora imati najmanje 5 karaktera")
    private String password;

    @NotBlank(message = "Email je obavezan")
    @Email(message = "Email nije u dobrom formatu")
    private String email;

    @NotBlank(message = "Ime je obavezno")
    private String firstName;

    @NotBlank(message = "Prezime je obavezno")
    private String lastName;

    @NotNull(message = "Datum rođenja je obavezan")
    @Past(message = "Datum rođenja mora biti u prošlosti")
    private LocalDate birthDate;

    private LocalDateTime registrationDate;

    @Enumerated(EnumType.STRING)
    private Role role;
}