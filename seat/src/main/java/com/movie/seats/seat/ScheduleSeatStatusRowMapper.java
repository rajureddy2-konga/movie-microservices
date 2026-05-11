package com.movie.seats.seat;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * @author DMITRII LEVKIN on 28/04/2026
 * @project MovieReservationSystem
 */
@Component
public class ScheduleSeatStatusRowMapper implements RowMapper<ScheduleSeatStatus> {
    @Override
    public ScheduleSeatStatus mapRow(ResultSet rs, int rowNum) throws SQLException {
        return ScheduleSeatStatus.builder()
                .statusId(rs.getLong("status_id"))
                .scheduleId(rs.getLong("schedule_id"))
                .seatId(rs.getLong("seat_id"))
                .status(SeatStatus.valueOf(rs.getString("status")))
                .reservedAt(rs.getObject("reserved_at", LocalDateTime.class))
                .reservedBy(rs.getLong("reserved_by"))
                .build();
    }
}
