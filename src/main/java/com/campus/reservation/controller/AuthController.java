package com.campus.reservation.controller;

import com.campus.reservation.dto.RegisterRequest;
import com.campus.reservation.service.UserService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserService users;

    public AuthController(UserService users) { this.users = users; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registration", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registration") RegisterRequest registration,
                           BindingResult errors, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                users.register(registration);
                redirect.addFlashAttribute("success", "Your account is ready. Sign in to continue.");
                return "redirect:/login";
            } catch (IllegalArgumentException ex) {
                errors.reject("registration", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                errors.reject("registration", "An account already uses this email.");
            }
        }
        registration.setPassword(null);
        return "register";
    }
}
