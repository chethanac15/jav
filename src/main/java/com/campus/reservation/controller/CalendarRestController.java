package com.campus.reservation.controller;

import com.campus.reservation.dto.CalendarEventDto;
import com.campus.reservation.exception.GlobalExceptionHandler.NotFound;
import com.campus.reservation.service.*;
import java.security.Principal;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/facilities")
public class CalendarRestController {
    private final FacilityService facilities;
    private final BookingService bookings;
    private final UserService users;

    public CalendarRestController(FacilityService facilities, BookingService bookings, UserService users) {
        this.facilities = facilities;
        this.bookings = bookings;
        this.users = users;
    }

    @GetMapping("/{id}/events")
    public List<CalendarEventDto> events(@PathVariable Long id, @RequestParam(required = false) String start,
                                         @RequestParam(required = false) String end,
                                         @RequestParam(defaultValue = "false") boolean rejected, Principal principal) {
        try {
            facilities.visible(id, users.require(principal.getName()).getRole());
            LocalDate today = LocalDate.now();
            LocalDate from = start == null ? today.minusMonths(1) : calendarDate(start);
            LocalDate through = end == null ? today.plusMonths(1) : calendarDate(end).minusDays(1);
            if (through.isBefore(from) || through.isAfter(from.plusYears(1))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid calendar range.");
            }
            return bookings.events(id, from, through, rejected);
        } catch (NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid calendar date.");
        }
    }

    private LocalDate calendarDate(String value) {
        return LocalDate.parse(value.substring(0, Math.min(value.length(), 10)));
    }
}
