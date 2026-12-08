package com.campus.reservation.controller;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.dto.BookingRequest;
import com.campus.reservation.entity.Role;
import com.campus.reservation.exception.BookingClashException;
import com.campus.reservation.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/bookings")
public class BookingController {
    private final BookingService bookings;
    private final FacilityService facilities;
    private final UserService users;
    private final AppProperties hours;

    public BookingController(BookingService bookings, FacilityService facilities, UserService users, AppProperties hours) {
        this.bookings = bookings;
        this.facilities = facilities;
        this.users = users;
        this.hours = hours;
    }

    @GetMapping("/new")
    public String form(@ModelAttribute("booking") BookingRequest request, Principal principal, Model model) {
        populate(model, users.require(principal.getName()).getRole());
        return "bookings/new";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("booking") BookingRequest request, BindingResult errors,
                         Principal principal, Model model, RedirectAttributes redirect) {
        var user = users.require(principal.getName());
        if (!errors.hasErrors()) {
            try {
                bookings.create(user, request);
                redirect.addFlashAttribute("success", "Booking submitted for admin approval.");
                return "redirect:/bookings/mine";
            } catch (BookingClashException ex) {
                model.addAttribute("clash", ex.getMessage());
                model.addAttribute("suggestion", ex.getSuggestion());
            } catch (IllegalArgumentException ex) {
                errors.reject("booking", ex.getMessage());
            }
        }
        populate(model, user.getRole());
        return "bookings/new";
    }

    @GetMapping("/mine")
    public String mine(@RequestParam(defaultValue = "upcoming") String tab, Principal principal, Model model) {
        if (!java.util.Set.of("upcoming", "past", "all").contains(tab)) tab = "upcoming";
        model.addAttribute("tab", tab);
        model.addAttribute("bookings", bookings.history(users.require(principal.getName()), tab));
        return "bookings/my-bookings";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            bookings.cancel(id, users.require(principal.getName()));
            redirect.addFlashAttribute("success", "Booking cancelled.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/bookings/mine?tab=all";
    }

    private void populate(Model model, Role role) {
        model.addAttribute("facilities", facilities.bookable(role));
        model.addAttribute("hours", hours);
    }
}
