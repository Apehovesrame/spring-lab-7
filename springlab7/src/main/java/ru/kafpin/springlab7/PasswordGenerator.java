package ru.kafpin.springlab7;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    private final static BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public static void main(String[] args) {
        String adminPass = "admin";
        String userPass = "user";

        System.out.printf("Хеш для %s - %s%n", adminPass, encoder.encode(adminPass));
        System.out.printf("Хеш для %s - %s%n", userPass, encoder.encode(userPass));
    }
}
