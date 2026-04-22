package com.movie.seats.seat;


import com.movie.common.CinemaDTO;
import jakarta.validation.Valid;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author DMITRII LEVKIN on 26/09/2024
 * @project MovieReservationSystem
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

        seatService.registerNewSeat(seatRegistrationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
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


    @GetMapping("/cinema/{cinemaId}")
    public List<SeatDTO> getSeatsByCinema(@PathVariable Long cinemaId) {
        log.info("Fetching seats for cinema with ID: {}", cinemaId);
        return seatService.getSeatsByCinema(cinemaId);
    }

    @GetMapping("/schedule/{scheduleId}")
    public List<SeatAvailabilityDTO> getSeatsBySchedule(@PathVariable Long scheduleId) {
        log.info("Fetching seats for schedule ID: {}", scheduleId);
        return seatService.getSeatsBySchedule(scheduleId);
    }

    @GetMapping("/cinema/{cinemaId}/total-seats")
    public TotalSeatsDTO getTotalSeatsByCinema(@PathVariable Long cinemaId) {
        log.info("Fetching total seats for cinema: {}", cinemaId);
        int totalSeats = seatService.getTotalSeatsByCinemaId(cinemaId);
        return new TotalSeatsDTO(totalSeats);
    }

    @GetMapping("/{seatId}/is-occupied")
    public ResponseEntity<?> checkSeatOccupation(@PathVariable("seatId") Long seatId) {
        boolean isOccupied = seatService.isSeatOccupied(seatId);
        return ResponseEntity.ok(isOccupied);
    }

    @PutMapping("/{seatId}/update-occupation")
    public ResponseEntity<?> updateSeatOccupation(@PathVariable("seatId") Long seatId, @RequestBody boolean isOccupied) {
        seatService.updateSeatOccupation(seatId, isOccupied);
        return ResponseEntity.ok(isOccupied);
    }

    @PutMapping("{seatId}")
    public ResponseEntity<?> updateSeats(@PathVariable("seatId") Long seatId, @RequestBody SeatUpdateRequest seatUpdateRequest) {
        log.info("Update seat: {}", seatUpdateRequest);
        seatService.updateSeat(seatId, seatUpdateRequest);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/schedule/{scheduleId}/create-all")
    public ResponseEntity<?> createSeatsForSchedule(@PathVariable("scheduleId") Long scheduleId, @RequestParam("cinemaId") Long cinemaId) {
        log.info("Creating seats for schedule ID: {} and cinema ID: {}", scheduleId, cinemaId);
        seatService.createSeatsForSchedule(scheduleId, cinemaId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/cinema/{cinemaId}/ensure-default-seats")
    public ResponseEntity<?> ensureDefaultSeatsForCinema(@PathVariable("cinemaId") Long cinemaId) {
        log.info("Ensuring default seats for cinema ID: {}", cinemaId);
        seatService.getTotalSeatsByCinemaId(cinemaId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/price/{seatType}")
    public BigDecimal getSeatPrice(@PathVariable("seatType") String seatType) {
        return seatService.getSeatPrice(seatType);
    }

    @GetMapping("/{seatId}/price")
    public ResponseEntity<?> getSeatPrice(@PathVariable Long seatId) {
        BigDecimal price = seatService.getSeatPrice(seatId);
        return ResponseEntity.ok(price);
    }

    @PostMapping("/load-csv")
    public ResponseEntity<String> loadSeatsFromCSV() {
        seatService.loadSeatsFromCSV();
        return ResponseEntity.ok("Seats loaded successfully.");
    }
    @DeleteMapping("/{seatId}")
    public ResponseEntity<?> deleteSeat(@PathVariable Long seatId) {
        log.info("Delete seat: {}",seatId);
        seatService.deleteSeatById(seatId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
