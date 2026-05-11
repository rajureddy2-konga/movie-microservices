package com.movie.seats.seat;

/**
 * @author GitHub Copilot
 * DTO for seat availability per schedule, combining Seat and ScheduleSeatStatus data
 */
public record SeatAvailabilityDTO(
        Long seatId,
        Integer seatNumber,
        String row,
        String type,
        Long screenId,
        Long scheduleId,
        boolean available
) {
}
