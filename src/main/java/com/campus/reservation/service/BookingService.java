package com.campus.reservation.service;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.dto.*;
import com.campus.reservation.entity.*;
import com.campus.reservation.exception.BookingClashException;
import com.campus.reservation.exception.GlobalExceptionHandler.NotFound;
import com.campus.reservation.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final FacilityRepository facilities;
    private final ClashDetectionService clashes;
    private final AppProperties properties;

    public BookingService(BookingRepository bookings, FacilityRepository facilities,
                          ClashDetectionService clashes, AppProperties properties) {
        this.bookings = bookings;
        this.facilities = facilities;
        this.clashes = clashes;
        this.properties = properties;
    }

    // All writes to a facility's schedule acquire the same lock before reading bookings.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void create(User user, BookingRequest request) {
        LocalDate date = request.getBookingDate();
        LocalTime start = request.getStartTime();
        LocalTime end = request.getEndTime();
        Duration duration = Duration.between(start, end);
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Choose an end time after the start.");
        }
        if (start.isBefore(properties.openTime()) || end.isAfter(properties.closeTime())) {
            throw new IllegalArgumentException("Choose a slot between " + properties.openTime()
                    + " and " + properties.closeTime() + ".");
        }
        if (duration.compareTo(Duration.ofMinutes(properties.minMinutes())) < 0
                || duration.compareTo(Duration.ofHours(properties.maxHours())) > 0) {
            throw new IllegalArgumentException("Bookings must last between " + properties.minMinutes()
                    + " minutes and " + properties.maxHours() + " hours.");
        }
        Facility facility = lock(request.getFacilityId());
        if (!date.atTime(start).isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Choose a future start time.");
        }
        if (!facility.isActive() || !facility.allows(user.getRole())) {
            throw new IllegalArgumentException("This facility is unavailable for your role.");
        }
        if (request.getExpectedAttendees() > facility.getCapacity()) {
            throw new IllegalArgumentException("This facility holds up to " + facility.getCapacity() + " people.");
        }
        if (clashes.overlaps(facility.getId(), date, start, end)) {
            throw new BookingClashException(clashes.nextSlot(facility.getId(), date.atTime(start), duration).orElse(null));
        }
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setFacility(facility);
        booking.setBookingDate(date);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setPurpose(request.getPurpose().strip());
        booking.setExpectedAttendees(request.getExpectedAttendees());
        bookings.save(booking);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void review(Long id, User reviewer, boolean approve, String reason) {
        Facility facility = lockForBooking(id);
        Booking booking = bookings.findById(id).orElseThrow(NotFound::new);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Only pending bookings can be reviewed.");
        }
        if (reason != null && reason.length() > 500) {
            throw new IllegalArgumentException("The rejection reason must be at most 500 characters.");
        }
        if (approve) {
            if (!facility.isActive() || !facility.allows(booking.getUser().getRole())
                    || booking.getExpectedAttendees() > facility.getCapacity()
                    || !booking.getStart().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("This booking no longer meets the facility or scheduling rules.");
            }
            if (clashes.overlapsApproved(facility.getId(), booking.getBookingDate(),
                    booking.getStartTime(), booking.getEndTime())) {
                throw new IllegalArgumentException("An approved booking already occupies this slot.");
            }
        }
        booking.setStatus(approve ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        booking.setRejectionReason(approve || reason == null || reason.isBlank() ? null : reason.strip());
        booking.setReviewedBy(reviewer);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancel(Long id, User user) {
        lockForBooking(id);
        Booking booking = bookings.findById(id).orElseThrow(NotFound::new);
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new NotFound();
        }
        if (!booking.isCancellable()) {
            throw new IllegalArgumentException("Only future pending or approved bookings can be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
    }

    public List<Booking> history(User user, String tab) {
        LocalDateTime now = LocalDateTime.now();
        return bookings.findByUserIdOrderByBookingDateDescStartTimeDesc(user.getId()).stream()
                .filter(b -> switch (tab) {
                    case "upcoming" -> b.getEnd().isAfter(now) && b.getStatus() != BookingStatus.CANCELLED
                            && b.getStatus() != BookingStatus.REJECTED;
                    case "past" -> !b.getEnd().isAfter(now);
                    default -> true;
                }).toList();
    }

    @Transactional(readOnly = true)
    public List<Booking> queue(BookingStatus status, Long facilityId, LocalDate date, Role role) {
        Specification<Booking> filters = (root, query, cb) -> {
            var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
            var user = root.join("user");
            root.fetch("facility");
            root.fetch("user");
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (facilityId != null) predicates.add(cb.equal(root.get("facility").get("id"), facilityId));
            if (date != null) predicates.add(cb.equal(root.get("bookingDate"), date));
            if (role != null) predicates.add(cb.equal(user.get("role"), role));
            query.orderBy(
                    cb.asc(cb.selectCase().when(cb.equal(root.get("status"), BookingStatus.PENDING), 0).otherwise(1)),
                    cb.asc(cb.selectCase().when(cb.equal(user.get("role"), Role.FACULTY), 0).otherwise(1)),
                    cb.asc(root.get("bookingDate")), cb.asc(root.get("startTime")), cb.asc(root.get("id")));
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
        return bookings.findAll(filters);
    }

    public List<CalendarEventDto> events(Long facilityId, LocalDate from, LocalDate through, boolean rejected) {
        Set<BookingStatus> statuses = EnumSet.of(BookingStatus.PENDING, BookingStatus.APPROVED);
        if (rejected) statuses.add(BookingStatus.REJECTED);
        return bookings.findByFacilityIdAndBookingDateBetweenAndStatusInOrderByBookingDateAscStartTimeAsc(
                facilityId, from, through, statuses).stream().map(b -> new CalendarEventDto(
                        b.getId(), switch (b.getStatus()) {
                            case PENDING -> "Pending";
                            case APPROVED -> "Approved";
                            case REJECTED -> "Rejected";
                            case CANCELLED -> "Cancelled";
                        }, b.getStart(), b.getEnd(), switch (b.getStatus()) {
                            case PENDING -> "#a64b13";
                            case APPROVED -> "#187353";
                            case REJECTED -> "#b43142";
                            case CANCELLED -> "#607087";
                        })).toList();
    }

    private Facility lockForBooking(Long id) {
        return lock(bookings.findFacilityId(id).orElseThrow(NotFound::new));
    }

    private Facility lock(Long id) {
        return facilities.lockById(id).orElseThrow(NotFound::new);
    }
}
