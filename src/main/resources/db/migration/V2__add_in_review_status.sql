-- Drop the existing check constraint
ALTER TABLE tasks DROP CONSTRAINT IF EXISTS tasks_status_check;

-- Add a new check constraint that includes IN_REVIEW status
ALTER TABLE tasks 
ADD CONSTRAINT tasks_status_check 
CHECK (status IN ('TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE', 'BLOCKED', 'CANCELLED'));
