package com.campus.reservation.controller;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.entity.FacilityType;
import com.campus.reservation.service.*;
import java.security.Principal;
import java.time.*;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/facilities")
public class FacilityController {
    private final FacilityService facilities;
    private final UserService users;
    private final AppProperties properties;

    public FacilityController(FacilityService facilities, UserService users, AppProperties properties) {
        this.facilities = facilities;
        this.users = users;
        this.properties = properties;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, @RequestParam(required = false) FacilityType type,
                       @RequestParam(required = false) Integer capacity,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime start,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime end,
                       Model model) {
        model.addAttribute("types", FacilityType.values());
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        model.addAttribute("capacity", capacity);
        model.addAttribute("date", date);
        model.addAttribute("start", start);
        model.addAttribute("end", end);
        try {
            model.addAttribute("facilities", facilities.browse(q, type, capacity, date, start, end));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("facilities", List.of());
        }
        return "facilities/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Principal principal, Model model) {
        var role = users.require(principal.getName()).getRole();
        var facility = facilities.visible(id, role);
        model.addAttribute("facility", facility);
        model.addAttribute("bookable", facility.isActive() && facility.allows(role));
        model.addAttribute("hours", properties);
        return "facilities/details";
    }
}
