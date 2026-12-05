
-- ============================================================
-- Prevent duplicate emails across students and employees.
-- Emails are normalised to lowercase.
-- ============================================================

BEGIN;

-- Trigger function shared by both tables.
CREATE OR REPLACE FUNCTION prevent_duplicate_person_email()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    -- Normalise email before checking or storing it.
    NEW.email := LOWER(TRIM(NEW.email));

    IF NEW.email IS NULL OR NEW.email = '' THEN
        RAISE EXCEPTION 'Email cannot be empty';
    END IF;

    -- Serialise concurrent registrations using the same email.
    PERFORM pg_advisory_xact_lock(
        hashtextextended(NEW.email, 0)
    );

    IF TG_TABLE_NAME = 'students' THEN

        IF EXISTS (
            SELECT 1
            FROM employees
            WHERE LOWER(email) = NEW.email
        ) THEN
            RAISE EXCEPTION
                'This email is already registered as an employee';
        END IF;

    ELSE

        IF EXISTS (
            SELECT 1
            FROM students
            WHERE LOWER(email) = NEW.email
        ) THEN
            RAISE EXCEPTION
                'This email is already registered as a student';
        END IF;

    END IF;

    RETURN NEW;
END;
$$;


-- Protect against case variations within each table.
CREATE UNIQUE INDEX uq_students_email_lower
    ON students (LOWER(email));

CREATE UNIQUE INDEX uq_employees_email_lower
    ON employees (LOWER(email));


-- Check student emails before insertion or email updates.
CREATE TRIGGER trg_student_email_unique
BEFORE INSERT OR UPDATE OF email ON students
FOR EACH ROW
EXECUTE FUNCTION prevent_duplicate_person_email();


-- Check employee emails before insertion or email updates.
CREATE TRIGGER trg_employee_email_unique
BEFORE INSERT OR UPDATE OF email ON employees
FOR EACH ROW
EXECUTE FUNCTION prevent_duplicate_person_email();

COMMIT;
