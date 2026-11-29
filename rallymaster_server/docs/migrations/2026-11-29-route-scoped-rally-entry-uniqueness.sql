-- A team is registered for one route, not globally for every route in a rally.
-- Preserve all existing entries while changing the uniqueness boundary from
-- (rally_id, ...) to (route_id, ...).

DO $$
DECLARE
  constraint_name text;
BEGIN
  FOR constraint_name IN
    SELECT constraint_record.conname
    FROM pg_constraint constraint_record
    JOIN pg_class table_record ON table_record.oid = constraint_record.conrelid
    WHERE table_record.relname = 'rally_entry'
      AND constraint_record.contype = 'u'
      AND pg_get_constraintdef(constraint_record.oid) ILIKE '%rally_id%'
      AND (
        pg_get_constraintdef(constraint_record.oid) ILIKE '%car_number%'
        OR pg_get_constraintdef(constraint_record.oid) ILIKE '%primary_device_id%'
      )
  LOOP
    EXECUTE format('ALTER TABLE rally_entry DROP CONSTRAINT %I', constraint_name);
  END LOOP;

  IF NOT EXISTS (
    SELECT 1
    FROM pg_constraint constraint_record
    WHERE constraint_record.conrelid = 'rally_entry'::regclass
      AND constraint_record.contype = 'u'
      AND pg_get_constraintdef(constraint_record.oid) ILIKE '%route_id%'
      AND pg_get_constraintdef(constraint_record.oid) ILIKE '%car_number%'
  ) THEN
    ALTER TABLE rally_entry
      ADD CONSTRAINT uq_rally_entry_route_car_number UNIQUE (route_id, car_number);
  END IF;

  IF NOT EXISTS (
    SELECT 1
    FROM pg_constraint constraint_record
    WHERE constraint_record.conrelid = 'rally_entry'::regclass
      AND constraint_record.contype = 'u'
      AND pg_get_constraintdef(constraint_record.oid) ILIKE '%route_id%'
      AND pg_get_constraintdef(constraint_record.oid) ILIKE '%primary_device_id%'
  ) THEN
    ALTER TABLE rally_entry
      ADD CONSTRAINT uq_rally_entry_route_primary_device UNIQUE (route_id, primary_device_id);
  END IF;
END $$;
