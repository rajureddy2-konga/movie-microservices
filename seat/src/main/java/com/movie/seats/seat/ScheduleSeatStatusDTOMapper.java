package com.movie.seats.seat;

import org.springframework.stereotype.Component;
import java.util.function.Function;

/**
 * @author DMITRII LEVKIN on 28/04/2026
 * @project MovieReservationSystem
 */
@Component
public class ScheduleSeatStatusDTOMapper implements Function<ScheduleSeatStatus, ScheduleSeatStatusDTO> {

    @Override
    public ScheduleSeatStatusDTO apply(ScheduleSeatStatus scheduleSeatStatus) {
        return new ScheduleSeatStatusDTO(
                scheduleSeatStatus.getStatusId(),
                scheduleSeatStatus.getScheduleId(),
                scheduleSeatStatus.getSeatId(),
                scheduleSeatStatus.getStatus(),
                scheduleSeatStatus.getReservedAt(),
                scheduleSeatStatus.getReservedBy()
        );
    }
}
