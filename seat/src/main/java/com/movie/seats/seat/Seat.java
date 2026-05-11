package com.movie.seats.seat;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * @author DMITRII LEVKIN on 25/09/2024
 * @project MovieReservationSystem
 * 
 * Seat entity represents physical seats in a screen.
 * Seats are static - they don't change per schedule.
 * Per-schedule availability is tracked in ScheduleSeatStatus table.
 */
@Entity
@Table(name = "seats", uniqueConstraints = {
        @UniqueConstraint(name = "unique_seat_in_screen", columnNames = {"screen_id", "seat_number", "row"})
})
public class Seat {
    @Id
    @SequenceGenerator(
            name = "seats_id_seq",
            sequenceName = "seats_id_seq"
    )
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long seatId;

    @NotNull
    @Column(nullable = false)
    private Integer seatNumber;

    @NotNull
    @Column(nullable = false)
    private String row;

    @NotNull
    @Column(nullable = false)
    private String type;

    @NotNull
    @Column(name = "screen_id", nullable = false)
    private Long screenId;

    // Constructors
    public Seat() {
    }

    public Seat(Long seatId, Integer seatNumber, String row, String type, Long screenId) {
        this.seatId = seatId;
        this.seatNumber = seatNumber;
        this.row = row;
        this.type = type;
        this.screenId = screenId;
    }

    public Seat(Integer seatNumber, String row, String type, Long screenId) {
        this.seatNumber = seatNumber;
        this.row = row;
        this.type = type;
        this.screenId = screenId;
    }

    // Getters
    public Long getSeatId() {
        return seatId;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public String getRow() {
        return row;
    }

    public String getType() {
        return type;
    }

    public Long getScreenId() {
        return screenId;
    }

    // Setters
    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

    public void setRow(String row) {
        this.row = row;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setScreenId(Long screenId) {
        this.screenId = screenId;
    }

    @Override
    public String toString() {
        return "Seat{" +
                "seatId=" + seatId +
                ", seatNumber=" + seatNumber +
                ", row='" + row + '\'' +
                ", type='" + type + '\'' +
                ", screenId=" + screenId +
                '}';
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Seat seat = (Seat) o;
        return Objects.equals(seatId, seat.seatId) && Objects.equals(seatNumber, seat.seatNumber) && Objects.equals(row, seat.row) && Objects.equals(type, seat.type) && Objects.equals(screenId, seat.screenId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatId, seatNumber, row, type, screenId);
    }

    // Builder pattern
    public static SeatBuilder builder() {
        return new SeatBuilder();
    }

    public static class SeatBuilder {
        private Long seatId;
        private Integer seatNumber;
        private String row;
        private String type;
        private Long screenId;

        public SeatBuilder seatId(Long seatId) {
            this.seatId = seatId;
            return this;
        }

        public SeatBuilder seatNumber(Integer seatNumber) {
            this.seatNumber = seatNumber;
            return this;
        }

        public SeatBuilder row(String row) {
            this.row = row;
            return this;
        }

        public SeatBuilder type(String type) {
            this.type = type;
            return this;
        }

        public SeatBuilder screenId(Long screenId) {
            this.screenId = screenId;
            return this;
        }

        public Seat build() {
            return new Seat(seatId, seatNumber, row, type, screenId);
        }
    }

}