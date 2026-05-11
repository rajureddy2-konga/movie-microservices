-- Step 1: Drop the old constraints and add new screen_id column
ALTER TABLE seats DROP CONSTRAINT IF EXISTS unique_seat_per_schedule_or_template;
ALTER TABLE seats DROP CONSTRAINT IF EXISTS idx_seats_schedule_id;

-- Step 2: Create a temporary screen for existing data (default mapping)
-- This assumes all existing seats should map to a default screen per cinema
-- In production, you'd want data migration script to properly assign screens

-- Step 3: Add screen_id column as nullable first
ALTER TABLE seats ADD COLUMN screen_id BIGINT;

-- Step 4: Update screen_id with a default screen per cinema
-- Assuming at least one screen exists per cinema after V3 migration
UPDATE seats s 
SET screen_id = (
    SELECT MIN(screen_id) FROM screens sc 
    WHERE sc.cinema_id = s.cinema_id
)
WHERE screen_id IS NULL AND cinema_id IS NOT NULL;

-- Step 5: Make screen_id NOT NULL and add foreign key
ALTER TABLE seats ALTER COLUMN screen_id SET NOT NULL;
ALTER TABLE seats ADD CONSTRAINT fk_seats_screen FOREIGN KEY (screen_id) REFERENCES screens(screen_id) ON DELETE CASCADE;

-- Step 6: Drop old columns that are now handled by ScheduleSeatStatus table
ALTER TABLE seats DROP COLUMN IF EXISTS schedule_id;
ALTER TABLE seats DROP COLUMN IF EXISTS is_occupied;
ALTER TABLE seats DROP COLUMN IF EXISTS cinema_id;

-- Step 7: Create new unique constraint based on screen and seat position
ALTER TABLE seats ADD CONSTRAINT unique_seat_in_screen UNIQUE(screen_id, seat_number, row);

-- Step 8: Create indexes for performance
CREATE INDEX idx_seats_screen_id ON seats(screen_id);
