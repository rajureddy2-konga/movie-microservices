-- Add screen_id column to schedules table for new architecture
ALTER TABLE schedules ADD COLUMN screen_id BIGINT;

-- Update existing schedules with a default screen_id (assuming cinemas have screens)
-- This is a placeholder; in production, you'd map properly
UPDATE schedules SET screen_id = 1 WHERE screen_id IS NULL;

-- Make screen_id NOT NULL
ALTER TABLE schedules ALTER COLUMN screen_id SET NOT NULL;

-- Add foreign key to screens table (assuming screens table exists)
-- ALTER TABLE schedules ADD CONSTRAINT fk_schedules_screen FOREIGN KEY (screen_id) REFERENCES screens(screen_id);