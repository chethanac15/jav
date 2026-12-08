package com.campus.reservation.exception;

import com.campus.reservation.dto.SlotSuggestion;

public class BookingClashException extends RuntimeException {
    private final SlotSuggestion suggestion;

    public BookingClashException(SlotSuggestion suggestion) {
        super("This facility already has a pending or approved booking during that time.");
        this.suggestion = suggestion;
    }

    public SlotSuggestion getSuggestion() { return suggestion; }
}
