package com.movie.cinema.cinema;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

/**
 * @author DMITRII LEVKIN on 28/04/2026
 * @project MovieReservationSystem
 * Screen/Hall entity representing individual theater screens within a cinema
 */
@Entity
@Table(name = "screens")
public class Screen {

    @Id
    @SequenceGenerator(
            name = "screens_id_seq",
            sequenceName = "screens_id_seq"
    )
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long screenId;

    @NotNull
    @Column(nullable = false)
    private String screenName;

    @NotNull
    @Column(nullable = false)
    private Integer totalSeats;

    @NotNull
    @Column(name = "cinema_id", nullable = false)
    private Long cinemaId;

    // Constructors
    public Screen() {
    }

    public Screen(Long screenId, String screenName, Integer totalSeats, Long cinemaId) {
        this.screenId = screenId;
        this.screenName = screenName;
        this.totalSeats = totalSeats;
        this.cinemaId = cinemaId;
    }

    public Screen(String screenName, Integer totalSeats, Long cinemaId) {
        this.screenName = screenName;
        this.totalSeats = totalSeats;
        this.cinemaId = cinemaId;
    }

    // Getters
    public Long getScreenId() {
        return screenId;
    }

    public String getScreenName() {
        return screenName;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public Long getCinemaId() {
        return cinemaId;
    }

    // Setters
    public void setScreenId(Long screenId) {
        this.screenId = screenId;
    }

    public void setScreenName(String screenName) {
        this.screenName = screenName;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public void setCinemaId(Long cinemaId) {
        this.cinemaId = cinemaId;
    }

    @Override
    public String toString() {
        return "Screen{" +
                "screenId=" + screenId +
                ", screenName='" + screenName + '\'' +
                ", totalSeats=" + totalSeats +
                ", cinemaId=" + cinemaId +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Screen screen = (Screen) o;
        return Objects.equals(screenId, screen.screenId) &&
                Objects.equals(screenName, screen.screenName) &&
                Objects.equals(totalSeats, screen.totalSeats) &&
                Objects.equals(cinemaId, screen.cinemaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(screenId, screenName, totalSeats, cinemaId);
    }

    // Builder pattern
    public static ScreenBuilder builder() {
        return new ScreenBuilder();
    }

    public static class ScreenBuilder {
        private Long screenId;
        private String screenName;
        private Integer totalSeats;
        private Long cinemaId;

        public ScreenBuilder screenId(Long screenId) {
            this.screenId = screenId;
            return this;
        }

        public ScreenBuilder screenName(String screenName) {
            this.screenName = screenName;
            return this;
        }

        public ScreenBuilder totalSeats(Integer totalSeats) {
            this.totalSeats = totalSeats;
            return this;
        }

        public ScreenBuilder cinemaId(Long cinemaId) {
            this.cinemaId = cinemaId;
            return this;
        }

        public Screen build() {
            return new Screen(screenId, screenName, totalSeats, cinemaId);
        }
    }
}
