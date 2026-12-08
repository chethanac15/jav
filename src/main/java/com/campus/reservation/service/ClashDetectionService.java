package com.campus.reservation.service;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.dto.SlotSuggestion;
import com.campus.reservation.entity.*;
import com.campus.reservation.repository.BookingRepository;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ClashDetectionService {
    private static final Set<BookingStatus> BLOCKING = Set.of(BookingStatus.PENDING, BookingStatus.APPROVED);
    private final BookingRepository bookings;
    private final AppProperties properties;

    public ClashDetectionService(BookingRepository bookings, AppProperties properties) {
        this.bookings = bookings;
        this.properties = properties;
    }

    public boolean overlaps(Long facilityId, LocalDate date, LocalTime start, LocalTime end) {
        return bookings.hasOverlap(facilityId, date, start, end, BLOCKING);
    }

    public boolean overlapsApproved(Long facilityId, LocalDate date, LocalTime start, LocalTime end) {
        return bookings.hasOverlap(facilityId, date, start, end, Set.of(BookingStatus.APPROVED));
    }

    public Optional<SlotSuggestion> nextSlot(Long facilityId, LocalDateTime requested, Duration duration) {
        LocalDate date = requested.toLocalDate();
        LocalDate deadline = date.plusDays(14);
        var byDate = bookings.findByFacilityIdAndBookingDateBetweenAndStatusInOrderByBookingDateAscStartTimeAsc(
                facilityId, date, deadline, BLOCKING).stream().collect(Collectors.groupingBy(Booking::getBookingDate));

        // Jump past each conflicting interval, preserving adjacent free windows.
        for (LocalDate day = date; !day.isAfter(deadline); day = day.plusDays(1)) {
            LocalDateTime candidate = day.atTime(properties.openTime());
            LocalDateTime close = day.atTime(properties.closeTime());
            if (day.equals(date) && requested.isAfter(candidate)) {
                candidate = requested;
            }
            for (Booking booking : byDate.getOrDefault(day, List.of())) {
                if (!candidate.plus(duration).isAfter(booking.getStart())) {
                    break;
                }
                if (booking.getEnd().isAfter(candidate)) {
                    candidate = booking.getEnd();
                }
            }
            LocalDateTime end = candidate.plus(duration);
            if (!end.isAfter(close)) {
                return Optional.of(new SlotSuggestion(day, candidate.toLocalTime(), end.toLocalTime()));
            }
        }
        return Optional.empty();
    }
}
