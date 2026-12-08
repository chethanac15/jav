package com.campus.reservation.dto;

import java.time.LocalDateTime;

public record CalendarEventDto(Long id, String title, LocalDateTime start, LocalDateTime end, String color) {}
