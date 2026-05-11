package com.movie.client.seatClient;


import com.movie.common.SeatDTO;
import com.movie.common.TotalSeatsDTO;

import com.movie.jwt.jwt.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author DMITRII LEVKIN on 04/10/2024
 * @project MovieReservationSystem
 * 
 * Updated to work with new seat-screen-schedule architecture
 */
@FeignClient(name = "seat", configuration = FeignConfig.class)
public interface SeatClient {
    
    // Seat management (screen-based)
    @GetMapping(value = "/api/v1/seats/screen/{screenId}/total-seats")
    TotalSeatsDTO getTotalSeatsByScreenId(@PathVariable("screenId") Long screenId);

    @GetMapping(value = "/api/v1/seats/{id}")
    SeatDTO getSeatById(@PathVariable("id") Long seatId);

    @GetMapping("/api/v1/seats/{seatId}/price")
    BigDecimal getSeatPriceById(@PathVariable("seatId") Long seatId);

    @GetMapping("/api/v1/seats/price/{seatType}")
    BigDecimal getSeatPriceByType(@PathVariable("seatType") String seatType);

    @GetMapping("/api/v1/seats/screen/{screenId}")
    List<SeatDTO> getSeatsByScreen(@PathVariable("screenId") Long screenId);

    @PutMapping("/api/v1/seats/{seatId}/update-occupation")
    void updateSeatOccupation(@PathVariable("seatId") Long seatId, @RequestParam("occupied") boolean occupied);

    // Schedule seat status management
    @PostMapping("/api/v1/seats/schedule/{scheduleId}/initialize")
    void initializeSeatsForSchedule(@PathVariable("scheduleId") Long scheduleId, @RequestParam("screenId") Long screenId);

    @PostMapping("/api/v1/seats/{seatId}/sell")
    void markSeatSold(@PathVariable("seatId") Long seatId, @RequestParam Long scheduleId, @RequestParam Long userId);

    @PostMapping("/api/v1/seats/{seatId}/reserve")
    void reserveSeat(@PathVariable("seatId") Long seatId, @RequestParam Long scheduleId, @RequestParam Long userId);

    @PostMapping("/api/v1/seats/{seatId}/hold")
    void holdSeat(@PathVariable("seatId") Long seatId, @RequestParam Long scheduleId, @RequestParam Long userId);

    @GetMapping("/api/v1/seats/schedule/{scheduleId}/reserved")
    List<Long> getReservedSeatIds(@PathVariable("scheduleId") Long scheduleId);

    @GetMapping("/api/v1/seats/schedule/{scheduleId}/available-count")
    Integer getAvailableSeatsCount(@PathVariable("scheduleId") Long scheduleId);
}
