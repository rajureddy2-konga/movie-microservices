package com.movie.seats.seat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * @author DMITRII LEVKIN on 26/09/2024
 * @project MovieReservationSystem
 */
public interface SeatDAO {
    // Seat operations
    List<Seat> selectAllSeats();
    Optional<Seat> selectSeatById(Long seatId);
    void insertSeat(Seat seat);
    void updateSeat(Seat updateSeat);
    List<Seat> selectSeatsByScreenId(Long screenId);
    int countSeatsByScreenId(Long screenId);
    void deleteSeatsById(Long seatId);
    boolean existSeatWithId(Long seatId);

    // Alias for backward compatibility
    List<Seat> selectSeatsByCinemaId(Long cinemaId);
    int countSeatsByCinemaId(Long cinemaId);
    List<Seat> selectSeatsByScheduleId(Long scheduleId);
    int countSeatsByScheduleId(Long scheduleId);

    // ScheduleSeatStatus operations
    void insertScheduleSeatStatus(ScheduleSeatStatus status);
    void updateScheduleSeatStatus(ScheduleSeatStatus status);
    Optional<ScheduleSeatStatus> selectScheduleSeatStatusBySeatAndSchedule(Long scheduleId, Long seatId);
    List<ScheduleSeatStatus> selectScheduleSeatStatusByScheduleId(Long scheduleId);
    List<Long> selectReservedSeatIdsByScheduleId(Long scheduleId);
    void deleteScheduleSeatStatusByScheduleAndSeat(Long scheduleId, Long seatId);
}
