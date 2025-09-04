-- Drop the existing check constraint if it exists
ALTER TABLE tasks DROP CONSTRAINT IF EXISTS tasks_status_check;

-- Add a new check constraint that includes all status values
ALTER TABLE tasks 
ADD CONSTRAINT tasks_status_check 
CHECK (status IN ('TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE', 'BLOCKED', 'CANCELLED'));
