package com.movie.seats.seat;

import com.movie.exceptions.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * @author DMITRII LEVKIN on 26/09/2024
 * @project MovieReservationSystem
 * 
 * Updated JDBC implementation supporting new schema:
 * - Seats are now tied to screens (not cinemas/schedules)
 * - Availability is tracked in schedule_seat_status table
 */
@Repository("seatJdbc")
public class SeatAccessService implements SeatDAO {

    private static final Logger log = LoggerFactory.getLogger(SeatAccessService.class);

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;
    private final SeatRowMapper seatRowMapper;
    private final ScheduleSeatStatusRowMapper scheduleSeatStatusRowMapper;

    public SeatAccessService(JdbcTemplate jdbcTemplate, DataSource dataSource, SeatRowMapper seatRowMapper, ScheduleSeatStatusRowMapper scheduleSeatStatusRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
        this.seatRowMapper = seatRowMapper;
        this.scheduleSeatStatusRowMapper = scheduleSeatStatusRowMapper;
    }

    // =============== SEAT OPERATIONS ===============

    @Override
    public List<Seat> selectAllSeats() {
        var sql = """
                SELECT seat_id, seat_number, row, type, screen_id
                FROM seats
                """;
        return jdbcTemplate.query(sql, seatRowMapper);
    }

    @Override
    public Optional<Seat> selectSeatById(Long seatId) {
        var sql = """
                SELECT seat_id, seat_number, row, type, screen_id
                FROM seats WHERE seat_id = ?
                """;
        try {
            Seat seat = jdbcTemplate.queryForObject(sql, seatRowMapper, seatId);
            return Optional.ofNullable(seat);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public void insertSeat(Seat seat) {
        var sql = """
                INSERT INTO seats (seat_number, row, type, screen_id) 
                VALUES (?, ?, ?, ?)
                """;
        jdbcTemplate.update(sql, seat.getSeatNumber(), seat.getRow(), seat.getType(), seat.getScreenId());
    }

    @Override
    public void updateSeat(Seat updateSeat) {
        var sql = """
                UPDATE seats SET seat_number=?, row=?, type=?, screen_id=?
                WHERE seat_id=?
                """;
        jdbcTemplate.update(sql, updateSeat.getSeatNumber(), updateSeat.getRow(), updateSeat.getType(), 
                updateSeat.getScreenId(), updateSeat.getSeatId());
    }

    @Override
    public List<Seat> selectSeatsByScreenId(Long screenId) {
        var sql = """
                SELECT seat_id, seat_number, row, type, screen_id
                FROM seats
                WHERE screen_id = ?
                ORDER BY row, seat_number
                """;
        return jdbcTemplate.query(sql, seatRowMapper, screenId);
    }

    @Override
    public int countSeatsByScreenId(Long screenId) {
        var sql = """
                SELECT COUNT(*) FROM seats WHERE screen_id = ?
                """;
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, screenId);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error counting seats for screen {}", screenId, e);
            return 0;
        }
    }

    @Override
    public void deleteSeatsById(Long seatId) {
        var sql = """
                DELETE FROM seats WHERE seat_id = ?
                """;
        int res = jdbcTemplate.update(sql, seatId);
        log.info("Delete seat: {} rows affected", res);
    }

    @Override
    public boolean existSeatWithId(Long seatId) {
        var sql = """
                SELECT COUNT(seat_id) FROM seats WHERE seat_id = ?
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, seatId);
        return count != null && count > 0;
    }

    // =============== SCHEDULE SEAT STATUS OPERATIONS ===============

    @Override
    public void insertScheduleSeatStatus(ScheduleSeatStatus status) {
        var sql = """
                INSERT INTO schedule_seat_status (schedule_id, seat_id, status, reserved_at, reserved_by)
                VALUES (?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(sql, status.getScheduleId(), status.getSeatId(), status.getStatus().name(), 
                status.getReservedAt(), status.getReservedBy());
    }

    @Override
    public void updateScheduleSeatStatus(ScheduleSeatStatus status) {
        var sql = """
                UPDATE schedule_seat_status 
                SET status = ?, reserved_at = ?, reserved_by = ?
                WHERE status_id = ?
                """;
        jdbcTemplate.update(sql, status.getStatus().name(), status.getReservedAt(), 
                status.getReservedBy(), status.getStatusId());
    }

    @Override
    public Optional<ScheduleSeatStatus> selectScheduleSeatStatusBySeatAndSchedule(Long scheduleId, Long seatId) {
        var sql = """
                SELECT status_id, schedule_id, seat_id, status, reserved_at, reserved_by
                FROM schedule_seat_status
                WHERE schedule_id = ? AND seat_id = ?
                """;
        try {
            ScheduleSeatStatus status = jdbcTemplate.queryForObject(sql, scheduleSeatStatusRowMapper, scheduleId, seatId);
            return Optional.ofNullable(status);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<ScheduleSeatStatus> selectScheduleSeatStatusByScheduleId(Long scheduleId) {
        var sql = """
                SELECT status_id, schedule_id, seat_id, status, reserved_at, reserved_by
                FROM schedule_seat_status
                WHERE schedule_id = ?
                ORDER BY seat_id
                """;
        return jdbcTemplate.query(sql, scheduleSeatStatusRowMapper, scheduleId);
    }

    @Override
    public List<Long> selectReservedSeatIdsByScheduleId(Long scheduleId) {
        var sql = """
                SELECT seat_id FROM schedule_seat_status
                WHERE schedule_id = ? AND status IN ('RESERVED', 'SOLD', 'HELD')
                """;
        return jdbcTemplate.queryForList(sql, Long.class, scheduleId);
    }

    @Override
    public void deleteScheduleSeatStatusByScheduleAndSeat(Long scheduleId, Long seatId) {
        var sql = """
                DELETE FROM schedule_seat_status
                WHERE schedule_id = ? AND seat_id = ?
                """;
        jdbcTemplate.update(sql, scheduleId, seatId);
    }

    @Override
    public List<Seat> selectSeatsByCinemaId(Long cinemaId) {
        return selectSeatsByScreenId(cinemaId);
    }

    @Override
    public int countSeatsByCinemaId(Long cinemaId) {
        return countSeatsByScreenId(cinemaId);
    }

    @Override
    public List<Seat> selectSeatsByScheduleId(Long scheduleId) {
        // For now, return empty as seats are per screen, not schedule
        return List.of();
    }

    @Override
    public int countSeatsByScheduleId(Long scheduleId) {
        return 0;
    }
}
