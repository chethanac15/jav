package com.campus.reservation.service;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.dto.SlotSuggestion;
import com.campus.reservation.entity.*;
import com.campus.reservation.repository.BookingRepository;
import java.time.*;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ClashDetectionServiceTest {
    private static final LocalDate DAY = LocalDate.of(2030, 5, 6);
    private static final Long FACILITY = 1L;
    private static final Set<BookingStatus> BLOCKING = Set.of(BookingStatus.PENDING, BookingStatus.APPROVED);
    private final BookingRepository bookings = mock(BookingRepository.class);
    private final ClashDetectionService service = new ClashDetectionService(bookings,
            new AppProperties(LocalTime.of(8, 0), LocalTime.of(20, 0), 30, 8));

    @Test
    void reportsOverlapWithPendingOrApprovedBooking() {
        modelOverlapWith(booking("09:00", "10:00"));
        assertTrue(service.overlaps(FACILITY, DAY, LocalTime.of(9, 30), LocalTime.of(10, 30)));
    }

    @Test
    void acceptsAdjacentSlotsOnBothSides() {
        modelOverlapWith(booking("09:00", "10:00"));
        assertFalse(service.overlaps(FACILITY, DAY, LocalTime.of(8, 0), LocalTime.of(9, 0)));
        assertFalse(service.overlaps(FACILITY, DAY, LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }

    @Test
    void suggestsFirstGapThatFitsTheFullDuration() {
        stubSchedule(booking("09:00", "10:00"), booking("10:30", "11:30"), booking("12:30", "13:00"));
        SlotSuggestion expected = new SlotSuggestion(DAY, LocalTime.of(11, 30), LocalTime.of(12, 30));
        assertEquals(expected, service.nextSlot(FACILITY, DAY.atTime(9, 30), Duration.ofHours(1)).orElseThrow());
    }

    @Test
    void continuesAtOpeningTimeWhenTheRequestedDayIsFull() {
        stubSchedule(booking("18:30", "19:45"));
        SlotSuggestion expected = new SlotSuggestion(DAY.plusDays(1), LocalTime.of(8, 0), LocalTime.of(9, 0));
        assertEquals(expected, service.nextSlot(FACILITY, DAY.atTime(19, 0), Duration.ofHours(1)).orElseThrow());
    }

    @Test
    void stopsAtTheFourteenDaySearchLimit() {
        var schedule = java.util.stream.IntStream.rangeClosed(0, 14).mapToObj(offset -> {
            Booking occupied = booking("08:00", "20:00");
            occupied.setBookingDate(DAY.plusDays(offset));
            return occupied;
        }).toArray(Booking[]::new);
        stubSchedule(schedule);
        assertTrue(service.nextSlot(FACILITY, DAY.atTime(9, 0), Duration.ofHours(1)).isEmpty());
    }

    private void modelOverlapWith(Booking existing) {
        when(bookings.hasOverlap(eq(FACILITY), eq(DAY), any(LocalTime.class), any(LocalTime.class), eq(BLOCKING)))
                .thenAnswer(call -> existing.getStartTime().isBefore(call.getArgument(3))
                        && existing.getEndTime().isAfter(call.getArgument(2)));
    }

    private void stubSchedule(Booking... schedule) {
        when(bookings.findByFacilityIdAndBookingDateBetweenAndStatusInOrderByBookingDateAscStartTimeAsc(
                FACILITY, DAY, DAY.plusDays(14), BLOCKING)).thenReturn(List.of(schedule));
    }

    private Booking booking(String start, String end) {
        Booking booking = new Booking();
        booking.setBookingDate(DAY);
        booking.setStartTime(LocalTime.parse(start));
        booking.setEndTime(LocalTime.parse(end));
        return booking;
    }
}
