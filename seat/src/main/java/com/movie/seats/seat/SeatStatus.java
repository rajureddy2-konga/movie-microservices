package com.movie.seats.seat;

/**
 * @author DMITRII LEVKIN on 28/04/2026
 * @project MovieReservationSystem
 * Enum for seat availability status in a schedule
 */
public enum SeatStatus {
    AVAILABLE("Available for booking"),
    RESERVED("Reserved but not paid"),
    SOLD("Sold/Booked"),
    HELD("Temporarily held during checkout");

    private final String description;

    SeatStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
