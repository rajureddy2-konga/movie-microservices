-- Create schedule_seat_status table for tracking per-schedule seat availability
-- This replaces the schedule_id and is_occupied columns in the seats table
CREATE TABLE schedule_seat_status (
    status_id SERIAL PRIMARY KEY,
    schedule_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    reserved_at TIMESTAMP,
    reserved_by BIGINT,
    CONSTRAINT fk_schedule_seat_status_schedule FOREIGN KEY (schedule_id) REFERENCES schedules(schedule_id) ON DELETE CASCADE,
    CONSTRAINT fk_schedule_seat_status_seat FOREIGN KEY (seat_id) REFERENCES seats(seat_id) ON DELETE CASCADE,
    CONSTRAINT unique_schedule_seat UNIQUE(schedule_id, seat_id),
    CONSTRAINT chk_status CHECK (status IN ('AVAILABLE', 'RESERVED', 'SOLD', 'HELD'))
);

CREATE INDEX idx_schedule_seat_status_schedule ON schedule_seat_status(schedule_id);
CREATE INDEX idx_schedule_seat_status_seat ON schedule_seat_status(seat_id);
CREATE INDEX idx_schedule_seat_status_status ON schedule_seat_status(status);
