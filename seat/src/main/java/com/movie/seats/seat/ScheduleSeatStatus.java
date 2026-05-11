package com.movie.seats.seat;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author DMITRII LEVKIN on 28/04/2026
 * @project MovieReservationSystem
 * Tracks per-schedule seat availability and reservation status
 * Enables clean separation: physical seats are static, availability is dynamic per showtime
 */
@Entity
@Table(name = "schedule_seat_status", uniqueConstraints = {
        @UniqueConstraint(name = "unique_schedule_seat", columnNames = {"schedule_id", "seat_id"})
})
public class ScheduleSeatStatus {

    @Id
    @SequenceGenerator(
            name = "schedule_seat_status_id_seq",
            sequenceName = "schedule_seat_status_id_seq"
    )
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long statusId;

    @NotNull
    @Column(nullable = false)
    private Long scheduleId;

    @NotNull
    @Column(nullable = false)
    private Long seatId;

    @NotNull
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private SeatStatus status; // AVAILABLE, RESERVED, SOLD, HELD

    @Column(name = "reserved_at")
    private LocalDateTime reservedAt;

    @Column(name = "reserved_by")
    private Long reservedBy; // User ID who reserved/booked

    // Constructors
    public ScheduleSeatStatus() {
    }

    public ScheduleSeatStatus(Long scheduleId, Long seatId, SeatStatus status) {
        this.scheduleId = scheduleId;
        this.seatId = seatId;
        this.status = status;
        this.reservedAt = LocalDateTime.now();
    }

    public ScheduleSeatStatus(Long statusId, Long scheduleId, Long seatId, SeatStatus status, LocalDateTime reservedAt, Long reservedBy) {
        this.statusId = statusId;
        this.scheduleId = scheduleId;
        this.seatId = seatId;
        this.status = status;
        this.reservedAt = reservedAt;
        this.reservedBy = reservedBy;
    }

    // Getters
    public Long getStatusId() {
        return statusId;
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    public Long getSeatId() {
        return seatId;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public Long getReservedBy() {
        return reservedBy;
    }

    // Setters
    public void setStatusId(Long statusId) {
        this.statusId = statusId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public void setReservedAt(LocalDateTime reservedAt) {
        this.reservedAt = reservedAt;
    }

    public void setReservedBy(Long reservedBy) {
        this.reservedBy = reservedBy;
    }

    @Override
    public String toString() {
        return "ScheduleSeatStatus{" +
                "statusId=" + statusId +
                ", scheduleId=" + scheduleId +
                ", seatId=" + seatId +
                ", status=" + status +
                ", reservedAt=" + reservedAt +
                ", reservedBy=" + reservedBy +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ScheduleSeatStatus that = (ScheduleSeatStatus) o;
        return Objects.equals(statusId, that.statusId) &&
                Objects.equals(scheduleId, that.scheduleId) &&
                Objects.equals(seatId, that.seatId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(statusId, scheduleId, seatId);
    }

    // Builder pattern
    public static ScheduleSeatStatusBuilder builder() {
        return new ScheduleSeatStatusBuilder();
    }

    public static class ScheduleSeatStatusBuilder {
        private Long statusId;
        private Long scheduleId;
        private Long seatId;
        private SeatStatus status;
        private LocalDateTime reservedAt;
        private Long reservedBy;

        public ScheduleSeatStatusBuilder statusId(Long statusId) {
            this.statusId = statusId;
            return this;
        }

        public ScheduleSeatStatusBuilder scheduleId(Long scheduleId) {
            this.scheduleId = scheduleId;
            return this;
        }

        public ScheduleSeatStatusBuilder seatId(Long seatId) {
            this.seatId = seatId;
            return this;
        }

        public ScheduleSeatStatusBuilder status(SeatStatus status) {
            this.status = status;
            return this;
        }

        public ScheduleSeatStatusBuilder reservedAt(LocalDateTime reservedAt) {
            this.reservedAt = reservedAt;
            return this;
        }

        public ScheduleSeatStatusBuilder reservedBy(Long reservedBy) {
            this.reservedBy = reservedBy;
            return this;
        }

        public ScheduleSeatStatus build() {
            return new ScheduleSeatStatus(statusId, scheduleId, seatId, status, reservedAt, reservedBy);
        }
    }
}
