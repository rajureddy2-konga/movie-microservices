-- Create screens table (theater halls/screens within a cinema)
CREATE TABLE screens (
    screen_id SERIAL PRIMARY KEY,
    screen_name VARCHAR(100) NOT NULL,
    total_seats INTEGER NOT NULL,
    cinema_id BIGINT NOT NULL,
    CONSTRAINT fk_screens_cinema FOREIGN KEY (cinema_id) REFERENCES cinemas(cinema_id) ON DELETE CASCADE,
    CONSTRAINT unique_screen_per_cinema UNIQUE(cinema_id, screen_name)
);

CREATE INDEX idx_screens_cinema_id ON screens(cinema_id);
