package com.movie.seats.seat;

import java.time.LocalDateTime;

/**
 * @author DMITRII LEVKIN on 28/04/2026
 * @project MovieReservationSystem
 */
public record ScheduleSeatStatusDTO(
        Long statusId,
        Long scheduleId,
        Long seatId,
        SeatStatus status,
        LocalDateTime reservedAt,
        Long reservedBy
) {
}
