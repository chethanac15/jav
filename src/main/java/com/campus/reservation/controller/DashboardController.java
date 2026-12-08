package com.campus.reservation.controller;

import com.campus.reservation.entity.BookingStatus;
import com.campus.reservation.repository.*;
import com.campus.reservation.service.UserService;
import java.security.Principal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final UserService users;
    private final FacilityRepository facilities;
    private final BookingRepository bookings;

    public DashboardController(UserService users, FacilityRepository facilities, BookingRepository bookings) {
        this.users = users;
        this.facilities = facilities;
        this.bookings = bookings;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Principal principal) {
        return "redirect:/dashboard/" + users.require(principal.getName()).getRole().name().toLowerCase(Locale.ROOT);
    }

    @GetMapping("/dashboard/student")
    public String student(Principal principal, Model model) {
        model.addAttribute("user", users.require(principal.getName()));
        return "dashboard-student";
    }

    @GetMapping("/dashboard/faculty")
    public String faculty(Principal principal, Model model) {
        model.addAttribute("user", users.require(principal.getName()));
        return "dashboard-faculty";
    }

    @GetMapping("/dashboard/admin")
    public String admin(Model model) {
        var metrics = new LinkedHashMap<String, Long>();
        metrics.put("Total facilities", facilities.count());
        metrics.put("Total bookings", bookings.count());
        metrics.put("Pending", bookings.countByStatus(BookingStatus.PENDING));
        metrics.put("Approved", bookings.countByStatus(BookingStatus.APPROVED));
        metrics.put("Rejected", bookings.countByStatus(BookingStatus.REJECTED));
        metrics.put("Today's bookings", bookings.countByBookingDate(LocalDate.now()));
        model.addAttribute("metrics", metrics);
        return "dashboard-admin";
    }
}
