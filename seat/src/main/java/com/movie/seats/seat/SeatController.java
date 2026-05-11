package com.movie.seats.seat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.movie.common.TotalSeatsDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * @author DMITRII LEVKIN on 26/09/2024
 * @project MovieReservationSystem
 * 
 * Refactored controller for new seat-screen-schedule architecture
 */
@RestController
@RequestMapping(path = "api/v1/seats")
public class SeatController {
    private static final Logger log = LoggerFactory.getLogger(SeatController.class);

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping
    public ResponseEntity<?> registerNewSeat(@Valid @RequestBody SeatRegistrationRequest seatRegistrationRequest, BindingResult bindingResult) {
        List<String> errorMessage = new ArrayList<>();
        log.info("New seat registration: {}", seatRegistrationRequest);

        if (bindingResult.hasErrors()) {
            for (ObjectError error : bindingResult.getAllErrors()) {
                errorMessage.add(error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errorMessage);
        }

        try {
            seatService.createSeatsForScreen(seatRegistrationRequest.screenId(), 5, 8);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public List<SeatDTO> getAllSeats() {
        return seatService.getAllSeats();
    }

    @GetMapping("/{seatId}")
    public ResponseEntity<SeatDTO> getSeat(@PathVariable("seatId") Long seatId) {
        SeatDTO seatDTO = seatService.getSeat(seatId);
        return ResponseEntity.ok(seatDTO);
    }

    @GetMapping("/screen/{screenId}")
    public List<SeatDTO> getSeatsByScreen(@PathVariable Long screenId) {
        log.info("Fetching seats for screen with ID: {}", screenId);
        return seatService.getSeatsByScreen(screenId);
    }

    @GetMapping("/schedule/{scheduleId}")
    public List<SeatAvailabilityDTO> getSeatsBySchedule(@PathVariable Long scheduleId) {
        log.info("Fetching seats for schedule ID: {}", scheduleId);
        return seatService.getSeatsBySchedule(scheduleId);
    }

    @GetMapping("/screen/{screenId}/total-seats")
    public TotalSeatsDTO getTotalSeatsByScreen(@PathVariable Long screenId) {
        log.info("Fetching total seats for screen: {}", screenId);
        int totalSeats = seatService.getTotalSeatsByScreenId(screenId);
        return new TotalSeatsDTO(totalSeats);
    }

    @PutMapping("{seatId}")
    public ResponseEntity<?> updateSeats(@PathVariable("seatId") Long seatId, @RequestBody SeatUpdateRequest seatUpdateRequest) {
        log.info("Update seat: {}", seatUpdateRequest);
        seatService.updateSeat(seatId, seatUpdateRequest);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/schedule/{scheduleId}/initialize")
    public ResponseEntity<?> initializeSeatsForSchedule(
            @PathVariable("scheduleId") Long scheduleId, 
            @RequestParam("screenId") Long screenId) {
        log.info("Initializing seats for schedule ID: {} on screen ID: {}", scheduleId, screenId);
        seatService.initializeSeatsForSchedule(scheduleId, screenId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/price/{seatType}")
    public BigDecimal getSeatPrice(@PathVariable("seatType") String seatType) {
        return seatService.getSeatPrice(seatType);
    }

    @GetMapping("/{seatId}/price")
    public ResponseEntity<?> getSeatPriceById(@PathVariable Long seatId) {
        BigDecimal price = seatService.getSeatPrice(seatId);
        return ResponseEntity.ok(price);
    }

    @DeleteMapping("/{seatId}")
    public ResponseEntity<?> deleteSeat(@PathVariable Long seatId) {
        log.info("Delete seat: {}", seatId);
        seatService.deleteSeatById(seatId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    // =============== SCHEDULE SEAT STATUS ENDPOINTS ===============

    @PostMapping("/{seatId}/reserve")
    public ResponseEntity<?> reserveSeat(
            @PathVariable Long seatId,
            @RequestParam Long scheduleId,
            @RequestParam Long userId) {
        log.info("Reserve seat {} for schedule {}", seatId, scheduleId);
        seatService.reserveSeat(scheduleId, seatId, userId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{seatId}/sell")
    public ResponseEntity<?> markSeatSold(
            @PathVariable Long seatId,
            @RequestParam Long scheduleId,
            @RequestParam Long userId) {
        log.info("Mark seat {} as SOLD for schedule {}", seatId, scheduleId);
        seatService.markSeatSold(scheduleId, seatId, userId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{seatId}/hold")
    public ResponseEntity<?> holdSeat(
            @PathVariable Long seatId,
            @RequestParam Long scheduleId,
            @RequestParam Long userId) {
        log.info("Hold seat {} for schedule {}", seatId, scheduleId);
        seatService.holdSeat(scheduleId, seatId, userId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/{seatId}/update-occupation")
    public ResponseEntity<?> updateSeatOccupation(
            @PathVariable Long seatId,
            @RequestParam boolean occupied) {
        log.info("Update seat occupation for seat {} to {}", seatId, occupied);
        seatService.updateSeatOccupation(seatId, occupied);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{seatId}/release")
    public ResponseEntity<?> releaseSeat(
            @PathVariable Long seatId,
            @RequestParam Long scheduleId) {
        log.info("Release seat {} for schedule {}", seatId, scheduleId);
        seatService.releaseSeat(scheduleId, seatId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/schedule/{scheduleId}/reserved")
    public ResponseEntity<List<Long>> getReservedSeatIds(@PathVariable Long scheduleId) {
        log.info("Fetching reserved/sold seat IDs for schedule {}", scheduleId);
        List<Long> reservedIds = seatService.getReservedSeatIds(scheduleId);
        return ResponseEntity.ok(reservedIds);
    }

    @GetMapping("/schedule/{scheduleId}/available-count")
    public ResponseEntity<Integer> getAvailableSeatsCount(@PathVariable Long scheduleId) {
        int count = seatService.getAvailableSeatsCount(scheduleId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/schedule/{scheduleId}/statuses")
    public ResponseEntity<List<ScheduleSeatStatusDTO>> getScheduleSeatStatuses(@PathVariable Long scheduleId) {
        List<ScheduleSeatStatusDTO> statuses = seatService.getScheduleSeatStatuses(scheduleId);
        return ResponseEntity.ok(statuses);
    }
}
