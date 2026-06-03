package com.cinema.controller;

import com.cinema.model.User;
import com.cinema.service.AuthService;

import java.util.Scanner;

public class AuthController {
    private final AuthService authService;
    private final Scanner scanner;

    public AuthController(AuthService authService, Scanner scanner) {
        this.authService = authService;
        this.scanner = scanner;
    }

    public User handleRegister() {
        System.out.println("\n--- REGISTER ---");
        System.out.print("Name    : ");
        String name = scanner.nextLine().trim();
        System.out.print("Email   : ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        try {
            User user = authService.register(name, email, password);
            System.out.println("✓ Registered successfully! Welcome, " + user.getName());
            return user;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
            return null;
        }
    }

    public User handleLogin() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Email   : ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        try {
            User user = authService.login(email, password);
            System.out.println("✓ Welcome back, " + user.getName() + "! [" + user.getRole() + "]");
            return user;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ " + e.getMessage());
            return null;
        }
    }

    public void handleLogout() {
        authService.getCurrentUser().ifPresent(u ->
                System.out.println("Goodbye, " + u.getName() + "!"));
        authService.logout();
    }
}
