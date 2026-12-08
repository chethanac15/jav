package com.campus.reservation.service;

import com.campus.reservation.config.AppProperties;
import com.campus.reservation.entity.*;
import com.campus.reservation.exception.GlobalExceptionHandler.NotFound;
import com.campus.reservation.repository.FacilityRepository;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacilityService {
    private final FacilityRepository facilities;
    private final ClashDetectionService clashes;
    private final AppProperties hours;

    public FacilityService(FacilityRepository facilities, ClashDetectionService clashes, AppProperties hours) {
        this.facilities = facilities;
        this.clashes = clashes;
        this.hours = hours;
    }

    public List<Facility> browse(String query, FacilityType type, Integer capacity,
                                 LocalDate date, LocalTime start, LocalTime end) {
        boolean checkTime = date != null || start != null || end != null;
        if (checkTime && (date == null || start == null || end == null || !end.isAfter(start))) {
            throw new IllegalArgumentException("Enter a date and a time range with the end after the start.");
        }
        if (checkTime && (start.isBefore(hours.openTime()) || end.isAfter(hours.closeTime())
                || !date.atTime(start).isAfter(LocalDateTime.now()))) {
            throw new IllegalArgumentException("Choose a future time range within operating hours.");
        }
        String term = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        return facilities.findByActiveTrueOrderByNameAsc().stream()
                .filter(f -> f.getName().toLowerCase(Locale.ROOT).contains(term)
                        || f.getLocation().toLowerCase(Locale.ROOT).contains(term))
                .filter(f -> type == null || f.getType() == type)
                .filter(f -> capacity == null || f.getCapacity() >= capacity)
                .filter(f -> !checkTime || !clashes.overlaps(f.getId(), date, start, end))
                .toList();
    }

    public List<Facility> all() { return facilities.findAllByOrderByNameAsc(); }

    public List<Facility> bookable(Role role) {
        return facilities.findByActiveTrueOrderByNameAsc().stream().filter(f -> f.allows(role)).toList();
    }

    public Facility require(Long id) {
        return facilities.findById(id).orElseThrow(NotFound::new);
    }

    public Facility visible(Long id, Role role) {
        Facility facility = require(id);
        if (!facility.isActive() && role != Role.ADMIN) {
            throw new NotFound();
        }
        return facility;
    }

    @Transactional
    public void save(Long id, Facility input) {
        if (!input.getType().getEligibleRoles().containsAll(input.getAllowedRoles())) {
            throw new IllegalArgumentException("Select only roles eligible for this facility type.");
        }
        Facility facility = id == null ? new Facility() : facilities.lockById(id).orElseThrow(NotFound::new);
        facility.setName(input.getName().strip());
        facility.setType(input.getType());
        facility.setCapacity(input.getCapacity());
        facility.setLocation(input.getLocation().strip());
        facility.setFloor(input.getFloor());
        facility.setDescription(input.getDescription());
        facility.setAmenities(input.getAmenities());
        facility.setActive(input.isActive());
        facility.getAllowedRoles().clear();
        facility.getAllowedRoles().addAll(input.getAllowedRoles());
        facilities.saveAndFlush(facility);
    }

    @Transactional
    public void deactivate(Long id) {
        facilities.lockById(id).orElseThrow(NotFound::new).setActive(false);
    }
}
