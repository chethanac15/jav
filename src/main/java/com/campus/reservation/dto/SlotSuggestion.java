package com.campus.reservation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record SlotSuggestion(LocalDate date, LocalTime startTime, LocalTime endTime) {}
