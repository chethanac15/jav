package com.campus.reservation.controller;

import com.campus.reservation.entity.*;
import com.campus.reservation.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final FacilityService facilities;
    private final BookingService bookings;
    private final UserService users;

    public AdminController(FacilityService facilities, BookingService bookings, UserService users) {
        this.facilities = facilities;
        this.bookings = bookings;
        this.users = users;
    }

    @InitBinder("facility")
    void bindFacility(WebDataBinder binder) {
        binder.setAllowedFields("name", "type", "capacity", "location", "floor",
                "description", "amenities", "active", "allowedRoles");
    }

    @GetMapping("/facilities")
    public String facilities(Model model) {
        model.addAttribute("facilities", facilities.all());
        return "admin/facilities";
    }

    @GetMapping("/facilities/new")
    public String createForm(Model model) {
        model.addAttribute("facility", new Facility());
        return facilityForm(null, model);
    }

    @GetMapping("/facilities/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("facility", facilities.require(id));
        return facilityForm(id, model);
    }

    @PostMapping({"/facilities", "/facilities/{id}"})
    public String save(@PathVariable(required = false) Long id, @Valid @ModelAttribute("facility") Facility facility,
                       BindingResult errors, Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                facilities.save(id, facility);
                redirect.addFlashAttribute("success", "Facility saved.");
                return "redirect:/admin/facilities";
            } catch (IllegalArgumentException ex) {
                errors.reject("facility", ex.getMessage());
            } catch (DataIntegrityViolationException ex) {
                errors.rejectValue("name", "duplicate", "A facility already uses this name.");
            }
        }
        return facilityForm(id, model);
    }

    @PostMapping("/facilities/{id}/deactivate")
    public String deactivate(@PathVariable Long id, RedirectAttributes redirect) {
        facilities.deactivate(id);
        redirect.addFlashAttribute("success", "Facility deactivated.");
        return "redirect:/admin/facilities";
    }

    @GetMapping("/bookings")
    public String bookings(@RequestParam(required = false) BookingStatus status,
                           @RequestParam(required = false) Long facilityId,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           @RequestParam(required = false) Role role, Model model) {
        model.addAttribute("bookings", bookings.queue(status, facilityId, date, role));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("facilities", facilities.all());
        model.addAttribute("status", status);
        model.addAttribute("facilityId", facilityId);
        model.addAttribute("date", date);
        model.addAttribute("role", role);
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/review")
    public String review(@PathVariable Long id, @RequestParam boolean approve,
                         @RequestParam(required = false) String reason, Principal principal, RedirectAttributes redirect) {
        try {
            bookings.review(id, users.require(principal.getName()), approve, reason);
            redirect.addFlashAttribute("success", approve ? "Booking approved." : "Booking rejected.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    private String facilityForm(Long id, Model model) {
        model.addAttribute("editId", id);
        model.addAttribute("types", FacilityType.values());
        model.addAttribute("roles", java.util.List.of(Role.STUDENT, Role.FACULTY));
        return "admin/facility-form";
    }
}
