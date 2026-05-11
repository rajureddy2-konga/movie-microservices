package com.movie.seats.seat;

import com.movie.amqp.RabbitMqMessageProducer;
import com.movie.client.cinemaClient.CinemaClient;
import com.movie.client.notification.NotificationRequest;
import com.movie.client.scheduleClient.ScheduleClient;
import com.movie.client.ticketClient.TicketClient;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import com.movie.exceptions.RequestValidationException;
import com.movie.exceptions.ResourceNotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import java.time.LocalDateTime;
import com.movie.common.ScheduleDTO;

/**
 * @author DMITRII LEVKIN on 26/09/2024
 * @project MovieReservationSystem
 */
@Service
@Transactional
public class SeatService {
    private static final Logger log = LoggerFactory.getLogger(SeatService.class);

    private final SeatDAO seatDAO;
    private final SeatDTOMapper seatDTOMapper;
    private final ScheduleSeatStatusDTOMapper scheduleSeatStatusDTOMapper;
    private final CinemaClient cinemaClient;
    private final ScheduleClient scheduleClient;
    private final TicketClient ticketClient;
    private final RabbitMqMessageProducer rabbitMqMessageProducer;

    @Value("${seats.resources}")
    private Resource csvFilePath;

    @Value("${seats.load.enabled:false}")
    private boolean loadSeatsEnabled;




    public SeatService(@Qualifier("seatJdbc") SeatDAO seatDAO, SeatDTOMapper seatDTOMapper, ScheduleSeatStatusDTOMapper scheduleSeatStatusDTOMapper, CinemaClient cinemaClient, ScheduleClient scheduleClient, TicketClient ticketClient, RabbitMqMessageProducer rabbitMqMessageProducer) {
        this.seatDAO = seatDAO;
        this.seatDTOMapper = seatDTOMapper;
        this.scheduleSeatStatusDTOMapper = scheduleSeatStatusDTOMapper;
        this.cinemaClient = cinemaClient;
        this.scheduleClient = scheduleClient;
        this.ticketClient = ticketClient;
        this.rabbitMqMessageProducer = rabbitMqMessageProducer;
    }

    public List<SeatDTO> getAllSeats() {
        return seatDAO.selectAllSeats()
                .stream()
                .map(seatDTOMapper)
                .collect(Collectors.toList());
    }

    public SeatDTO getSeat(Long seatId) {
        return seatDAO.selectSeatById(seatId)
                .map(seatDTOMapper)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Seat with id [%s] not found".formatted(seatId))
                );
    }

    public BigDecimal getSeatPrice(String seatType) {
        return SeatType.getPriceByType(seatType);
    }

    public BigDecimal getSeatPrice(Long seatId) {
        Optional<Seat> seatOptional = seatDAO.selectSeatById(seatId);
        if (seatOptional.isPresent()) {
            Seat seat = seatOptional.get();
            SeatType seatType = SeatType.valueOf(seat.getType().toUpperCase());
            return seatType.getPrice();
        } else {
            throw new ResourceNotFoundException("Seat not found with ID: " + seatId);
        }

}

    public void registerNewSeat(SeatRegistrationRequest seatRegistrationRequest) {

        Seat seat = new Seat();
        seat.setSeatNumber(seatRegistrationRequest.seatNumber());
        seat.setRow(seatRegistrationRequest.row());
        seat.setScreenId(seatRegistrationRequest.screenId());

        SeatType seatType = SeatType.valueOf(seatRegistrationRequest.type().toUpperCase());
        seat.setType(seatType.name());

        seatDAO.insertSeat(seat);



        NotificationRequest notificationRequest = new NotificationRequest(
                seat.getScreenId(), "New seats created", "The seats have been created."
        );

        rabbitMqMessageProducer.publish(
                notificationRequest,
                "internal.exchange",
                "internal.notification.routing-key"
        );
    }

    public List<SeatDTO> getSeatsByScreen(Long screenId) {
        return seatDAO.selectSeatsByScreenId(screenId)
                .stream()
                .map(seatDTOMapper)
                .collect(Collectors.toList());
    }

    public List<SeatDTO> getSeatsByCinema(Long cinemaId) {
        return getSeatsByScreen(cinemaId);
    }

    public int getTotalSeatsByCinemaId(Long cinemaId) {
        return getTotalSeatsByScreenId(cinemaId);
    }

    public List<SeatAvailabilityDTO> getSeatsBySchedule(Long scheduleId) {
        ScheduleDTO schedule = scheduleClient.getScheduleById(scheduleId);
        Long screenId = schedule.screenId();
        List<Seat> seats = seatDAO.selectSeatsByScreenId(screenId);
        List<Long> reservedSeatIds = seatDAO.selectReservedSeatIdsByScheduleId(scheduleId);

        return seats.stream()
                .map(seat -> new SeatAvailabilityDTO(
                        seat.getSeatId(),
                        seat.getSeatNumber(),
                        seat.getRow(),
                        seat.getType(),
                        seat.getScreenId(),
                        scheduleId,
                        !reservedSeatIds.contains(seat.getSeatId())
                ))
                .sorted((SeatAvailabilityDTO first, SeatAvailabilityDTO second) -> {
                    int rowComparison = first.row().compareTo(second.row());
                    if (rowComparison != 0) {
                        return rowComparison;
                    }
                    return first.seatNumber().compareTo(second.seatNumber());
                })
                .collect(Collectors.toList());
    }

    private void ensureDefaultSeatsForScreen(Long screenId) {
        if (screenId == null) {
            return;
        }
        int existingCount = seatDAO.countSeatsByScreenId(screenId);
        if (existingCount > 0) {
            log.debug("Template seats already exist for screen {}: {} seats", screenId, existingCount);
            return;
        }
        log.info("No template seats found for screen {}. Generating default seat inventory (40 seats: 5 rows x 8 seats).", screenId);
        generateDefaultSeatsForScreen(screenId, 5, 8);
        log.info("Successfully created template seats for screen {}", screenId);
    }

    private void generateDefaultSeatsForScreen(Long screenId, int rows, int seatsPerRow) {
        for (int r = 0; r < rows; r++) {
            String row = String.valueOf((char)('A' + r));
            for (int seatNumber = 1; seatNumber <= seatsPerRow; seatNumber++) {
                Seat seat = new Seat();
                seat.setScreenId(screenId);
                seat.setRow(row);
                seat.setSeatNumber(seatNumber);
                seat.setType(getDefaultSeatType(row, seatNumber));
                seatDAO.insertSeat(seat);
            }
        }
    }

    private String getDefaultSeatType(String row, int seatNumber) {
        // Row E is for VIP seats
        if ("E".equals(row)) {
            return SeatType.VIP.name();
        }
        // Standard seats for all other rows
        return SeatType.STANDARD.name();
    }

    public void  updateSeat(Long seatId,SeatUpdateRequest seatUpdateRequest){
        Seat seat = seatDAO.selectSeatById(seatId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Seat with [%s] not found".formatted(seatId)));

        seat.setSeatId(seatId);
        boolean changes = false;


        if (seatUpdateRequest.seatNumber() != null) {
            if (!seat.getSeatNumber().equals(seatUpdateRequest.seatNumber())) {
                throw new IllegalArgumentException("Seat number cannot be changed.");
            }
        }

        if (seatUpdateRequest.row() != null) {
            if (!seat.getRow().equals(seatUpdateRequest.row())) {
                throw new IllegalArgumentException("Row cannot be changed.");
            }
        }

        if (seatUpdateRequest.type() != null && !seat.getType().equals(seatUpdateRequest.type())) {
            seat.setType(seatUpdateRequest.type());
            changes = true;
        }

        if (seatUpdateRequest.screenId() != null && !seat.getScreenId().equals(seatUpdateRequest.screenId())) {
            seat.setScreenId(seatUpdateRequest.screenId());
            changes = true;
        }

        if (seatUpdateRequest.screenId() != null && !seat.getScreenId().equals(seatUpdateRequest.screenId())) {
            seat.setScreenId(seatUpdateRequest.screenId());
            changes = true;
        }

        if (!changes) {
            throw new RequestValidationException("No changes detected");
        }
            seatDAO.updateSeat(seat);

    }

    public void initializeSeatsForSchedule(Long scheduleId, Long screenId) {
        log.info("initializeSeatsForSchedule called: scheduleId={}, screenId={}", scheduleId, screenId);
        
        // Ensure screen has template seats
        ensureDefaultSeatsForScreen(screenId);
        
        // Create schedule_seat_status records for all screen seats with AVAILABLE status
        List<Seat> screenSeats = seatDAO.selectSeatsByScreenId(screenId);
        for (Seat seat : screenSeats) {
            // Check if status already exists (shouldn't happen, but be safe)
            Optional<ScheduleSeatStatus> existing = seatDAO.selectScheduleSeatStatusBySeatAndSchedule(scheduleId, seat.getSeatId());
            if (existing.isEmpty()) {
                ScheduleSeatStatus status = new ScheduleSeatStatus(scheduleId, seat.getSeatId(), SeatStatus.AVAILABLE);
                seatDAO.insertScheduleSeatStatus(status);
            }
        }
        
        log.info("Initialized {} seats for schedule {}", screenSeats.size(), scheduleId);
    }

    public void reserveSeat(Long scheduleId, Long seatId, Long userId) {
        updateSeatStatus(scheduleId, seatId, SeatStatus.RESERVED, userId);
    }

    public void markSeatSold(Long scheduleId, Long seatId, Long userId) {
        updateSeatStatus(scheduleId, seatId, SeatStatus.SOLD, userId);
    }

    public void holdSeat(Long scheduleId, Long seatId, Long userId) {
        updateSeatStatus(scheduleId, seatId, SeatStatus.HELD, userId);
    }

    public void releaseSeat(Long scheduleId, Long seatId) {
        seatDAO.deleteScheduleSeatStatusByScheduleAndSeat(scheduleId, seatId);
    }

    public List<Long> getReservedSeatIds(Long scheduleId) {
        return seatDAO.selectReservedSeatIdsByScheduleId(scheduleId);
    }

    public int getAvailableSeatsCount(Long scheduleId) {
        ScheduleDTO schedule = scheduleClient.getScheduleById(scheduleId);
        Long screenId = schedule.screenId();
        int total = seatDAO.countSeatsByScreenId(screenId);
        int reserved = seatDAO.selectReservedSeatIdsByScheduleId(scheduleId).size();
        return total - reserved;
    }

    public List<ScheduleSeatStatusDTO> getScheduleSeatStatuses(Long scheduleId) {
        return seatDAO.selectScheduleSeatStatusByScheduleId(scheduleId).stream()
                .map(scheduleSeatStatusDTOMapper)
                .collect(Collectors.toList());
    }

    private void updateSeatStatus(Long scheduleId, Long seatId, SeatStatus status, Long userId) {
        Optional<ScheduleSeatStatus> existing = seatDAO.selectScheduleSeatStatusBySeatAndSchedule(scheduleId, seatId);
        if (existing.isPresent()) {
            ScheduleSeatStatus s = existing.get();
            s.setStatus(status);
            if (userId != null) s.setReservedBy(userId);
            s.setReservedAt(LocalDateTime.now());
            seatDAO.updateScheduleSeatStatus(s);
        } else {
            ScheduleSeatStatus s = new ScheduleSeatStatus();
            s.setScheduleId(scheduleId);
            s.setSeatId(seatId);
            s.setStatus(status);
            if (userId != null) s.setReservedBy(userId);
            s.setReservedAt(LocalDateTime.now());
            seatDAO.insertScheduleSeatStatus(s);
        }
    }


    public void loadSeatsFromCSV() {
        log.info("Loading seats from csv...Started");
        if (!loadSeatsEnabled) {
            log.info("Skipping seat loading during initialization.");
            return;
        }

        try (CSVReader csvReader = new CSVReader(new InputStreamReader(csvFilePath.getInputStream()))) {
            String[] values;
            boolean headerSkipped = false;

            while ((values = csvReader.readNext()) != null) {
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }

                String cinemaName = values[0];
                List<String> rows = parseRows(values[1]);
                JSONObject details = new JSONObject(values[2].replace("'", "\""));

                log.info("Processing cinema: {}", cinemaName);
                Long cinemaId = getCinema(cinemaName);
                log.info("Fetched cinema ID: {}", cinemaId);

                if (cinemaId != null) {
                    for (String row : rows) {
                        String seatDetails = details.getString(row);
                        log.info("Processing seats for row: {}", row);
                        processSeats(row, seatDetails, cinemaId);
                    }
                } else {
                    log.warn("No cinema ID found for {}", cinemaName);
                }
            }
        } catch (IOException | CsvValidationException e) {
            log.error("Failed to load seats from CSV: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to load seats from CSV", e);
        }

    }

    private List<String> parseRows(String rowsString) {
        return Arrays.asList(rowsString.replace("[", "").replace("]", "").replace("'", "").split(", "));
    }


    private void processSeats(String row, String seatDetails, Long cinemaId) {

        int seatCount = parseSeatCount(seatDetails); ////  6 seats to 6)


        int vipCount = extractSeatCount(seatDetails, "VIP");
        int disabledCount = extractSeatCount(seatDetails, "disabled");


        for (int i = 1; i <= seatCount; i++) {
            Seat seat = new Seat();
            seat.setRow(row);
            seat.setSeatNumber(i);
            seat.setScreenId(cinemaId);


            if (disabledCount > 0) {
                seat.setType("disabled");
                disabledCount--;
            } else if (vipCount > 0) {
                seat.setType("VIP");
                vipCount--;
            } else {
                seat.setType("standard");
            }

            seatDAO.insertSeat(seat);
        }
    }


    private int extractSeatCount(String seatDetails, String seatType) {  //// extract seat for vip,disable

        String pattern = "\\((\\d+) " + seatType + "\\)";
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(seatDetails);

        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 0;
    }

    private int parseSeatCount(String seatDetails) {  ///parse 1 seat to 1

        String[] parts = seatDetails.split(" ");
        return Integer.parseInt(parts[0]);
    }

    private Long getCinema(String cinemaName) {
        log.info("Fetching CinemaDTO for: {} ",cinemaName);
        try {
            Long id = cinemaClient.getCinemaIdByName(cinemaName);
            log.info("Cinema ID: {}", id);
            return id;
        } catch (  ResourceNotFoundException e) {
            log.error("Failed to fetch Cinema ID for {}: {}", cinemaName, e.getMessage());
            return null;
        }
    }

    public int getTotalSeatsByScreenId(Long screenId) {
        log.info("getTotalSeatsByScreenId called for screen: {}", screenId);
        ensureDefaultSeatsForScreen(screenId);
        int totalSeats = seatDAO.countSeatsByScreenId(screenId);
        log.info("Total template seats (schedule_id = NULL) for screen {}: {}", screenId, totalSeats);
        return totalSeats;
    }

    public void createSeatsForScreen(Long screenId, int rows, int seatsPerRow) {
        generateDefaultSeatsForScreen(screenId, rows, seatsPerRow);
    }

    public boolean isSeatOccupied(Long seatId) {
        return seatDAO.selectSeatById(seatId)
                .map(seat -> false)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Seat with id [%s] not found".formatted(seatId))
                );
    }

    public void updateSeatOccupation(Long seatId, boolean occupied) {
        Seat seat = seatDAO.selectSeatById(seatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat with id [%s] not found".formatted(seatId)));

        // Note: Occupation is tracked per schedule in ScheduleSeatStatus, not on the seat itself

        if (occupied) {
            NotificationRequest notificationRequest = new NotificationRequest(
                    seat.getScreenId(), "Seat Booked", "The seat " + seat.getSeatNumber() + " in row " + seat.getRow() + " has been booked."
            );

            rabbitMqMessageProducer.publish(
                    notificationRequest,
                    "internal.exchange",
                    "internal.notification.routing-key"
            );
        }
    }

    public void deleteSeatById(Long seatId) {
        if (!seatDAO.existSeatWithId(seatId)) {
            throw new ResourceNotFoundException(
                    "Seat with id [%s] not found".
                            formatted(seatId));
        }
        seatDAO.deleteSeatsById(seatId);
    }
}