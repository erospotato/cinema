package com.cinema.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/error")
public class GlobalExceptionHandler implements ErrorController {

    @GetMapping
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute("jakarta.servlet.error.status_code");
        Object message = request.getAttribute("jakarta.servlet.error.message");
        Object exception = request.getAttribute("jakarta.servlet.error.exception");

        int statusCode = status != null ? (Integer) status : 500;
        String errorMessage = getErrorMessage(statusCode, message, exception);
        String errorTitle = getErrorTitle(statusCode);

        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", errorTitle);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("timestamp", System.currentTimeMillis());

        return "error";
    }

    private String getErrorTitle(int statusCode) {
        switch (statusCode) {
            case 400:
                return "Bad Request";
            case 403:
                return "Access Denied";
            case 404:
                return "Page Not Found";
            case 500:
                return "Server Error";
            default:
                return "Error";
        }
    }

    private String getErrorMessage(int statusCode, Object message, Object exception) {
        if (message != null && !message.toString().isEmpty()) {
            return message.toString();
        }

        switch (statusCode) {
            case 400:
                return "The request was invalid or malformed.";
            case 403:
                return "You don't have permission to access this resource.";
            case 404:
                return "The page you're looking for doesn't exist. It might have been moved or deleted.";
            case 500:
                return "Something went wrong on our end. Please try again later.";
            default:
                return "An unexpected error occurred. Please try again.";
        }
    }
}
