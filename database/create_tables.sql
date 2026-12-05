
BEGIN;


-- ============================================================
-- 1. ACADEMIC FOUNDATION
-- ============================================================

-- Academic domains/programs, e.g. CSE, ECE.
CREATE TABLE domains (
    domain_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    program VARCHAR(100) NOT NULL,
    batch VARCHAR(20),
    capacity INTEGER CHECK (capacity IS NULL OR capacity >= 0),
    qualification VARCHAR(200)
);


-- Student specialisations, e.g. AI, Data Science.
CREATE TABLE specialisation (
    specialisation_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    year INTEGER,
    credits_required INTEGER CHECK (
        credits_required IS NULL OR credits_required >= 0
    )
);


-- Course information, including credits used in grade calculation.
CREATE TABLE courses (
    course_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    year INTEGER,
    term VARCHAR(30),
    faculty VARCHAR(150),
    credits INTEGER NOT NULL CHECK (credits > 0),
    capacity INTEGER CHECK (capacity IS NULL OR capacity >= 0)
);


-- Maps letter grades to numerical grade points.
CREATE TABLE grades (
    grade_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    letter_grade VARCHAR(5) NOT NULL UNIQUE,
    grade_points NUMERIC(4,2) NOT NULL CHECK (
        grade_points >= 0 AND grade_points <= 10
    ),
    comment TEXT
);


-- ============================================================
-- 2. DEPARTMENTS AND EMPLOYEES
-- ============================================================

CREATE TABLE departments (
    department_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    capacity INTEGER CHECK (capacity IS NULL OR capacity >= 0)
);


CREATE TABLE employees (
    employee_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(255) NOT NULL UNIQUE,
    title VARCHAR(100),
    photograph_path TEXT,
    department_id BIGINT NOT NULL,

    CONSTRAINT fk_employee_department
        FOREIGN KEY (department_id)
        REFERENCES departments(department_id)
);


-- ============================================================
-- 3. STUDENT INFORMATION
-- ============================================================

CREATE TABLE students (
    student_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    roll_number VARCHAR(30) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(255) NOT NULL UNIQUE,

    photograph_path TEXT,
    cgpa NUMERIC(4,2),
    total_credits INTEGER NOT NULL DEFAULT 0,
    graduation_year INTEGER,

    domain_id BIGINT NOT NULL,
    specialisation_id BIGINT,

    CONSTRAINT fk_student_domain
        FOREIGN KEY (domain_id)
        REFERENCES domains(domain_id),

    CONSTRAINT fk_student_specialisation
        FOREIGN KEY (specialisation_id)
        REFERENCES specialisation(specialisation_id),

    CONSTRAINT chk_student_cgpa
        CHECK (cgpa IS NULL OR (cgpa >= 0 AND cgpa <= 10)),

    CONSTRAINT chk_student_credits
        CHECK (total_credits >= 0)
);


-- ============================================================
-- 4. STUDENT COURSE RECORDS
-- ============================================================

-- Stores the courses taken by students and the grades obtained.
-- completed_at is an additional field so the backend can
-- calculate academic performance up to a particular date.
CREATE TABLE student_courses (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    grade_id BIGINT NOT NULL,

    comments TEXT,
    completed_at DATE NOT NULL,

    attempt_number INTEGER NOT NULL DEFAULT 1
        CHECK (attempt_number > 0),

    CONSTRAINT uq_student_course_attempt
        UNIQUE (student_id, course_id, attempt_number),

    CONSTRAINT fk_student_courses_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    CONSTRAINT fk_student_courses_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id),

    CONSTRAINT fk_student_courses_grade
        FOREIGN KEY (grade_id)
        REFERENCES grades(grade_id)
);

-- ============================================================
-- 5. ORGANISATIONS
-- ============================================================

-- Organisations that provide placement opportunities.
CREATE TABLE organisations (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    address TEXT
);


-- ============================================================
-- 6. PLACEMENT OFFERS
-- ============================================================

CREATE TABLE placement (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    organisation_id BIGINT NOT NULL,
    profile VARCHAR(150) NOT NULL,
    description TEXT,
    intake INTEGER NOT NULL CHECK (intake > 0),

    -- Minimum weighted grade-point average required.
    minimum_grade NUMERIC(4,2) NOT NULL CHECK (
        minimum_grade >= 0 AND minimum_grade <= 10
    ),

    -- Additional lifecycle fields for managing offers.
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN'
        CHECK (status IN ('DRAFT', 'OPEN', 'CLOSED')),

    application_deadline TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_placement_organisation
        FOREIGN KEY (organisation_id)
        REFERENCES organisations(id)
);


-- ============================================================
-- 7. PLACEMENT ELIGIBILITY FILTERS
-- ============================================================

-- Each row represents an allowed domain/specialisation
-- combination for a placement.
--
-- Multiple rows allow multiple combinations.
-- A NULL domain or specialisation means that dimension
-- is unrestricted for that particular row.
-- No rows for an offer means no domain/specialisation restriction.
CREATE TABLE placement_filter (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    placement_id BIGINT NOT NULL,
    specialisation_id BIGINT,
    domain_id BIGINT,

    CONSTRAINT fk_filter_placement
        FOREIGN KEY (placement_id)
        REFERENCES placement(id),

    CONSTRAINT fk_filter_specialisation
        FOREIGN KEY (specialisation_id)
        REFERENCES specialisation(specialisation_id),

    CONSTRAINT fk_filter_domain
        FOREIGN KEY (domain_id)
        REFERENCES domains(domain_id),

    CONSTRAINT chk_filter_has_criterion
        CHECK (
            specialisation_id IS NOT NULL
            OR domain_id IS NOT NULL
        )
);


-- ============================================================
-- 8. PLACEMENT APPLICATIONS
-- ============================================================

-- Stores applications submitted by students.
CREATE TABLE placement_student (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    placement_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,

    -- File storage path/URL, not the actual CV binary.
    cv_application TEXT NOT NULL,

    about TEXT,

    -- NULL = pending, TRUE = accepted, FALSE = rejected.
    acceptance BOOLEAN DEFAULT NULL,

    comments TEXT,

    applied_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Snapshot of the student's calculated grade at application time.
    grade_at_application NUMERIC(4,2) NOT NULL CHECK (
        grade_at_application >= 0
        AND grade_at_application <= 10
    ),

    CONSTRAINT fk_application_placement
        FOREIGN KEY (placement_id)
        REFERENCES placement(id),

    CONSTRAINT fk_application_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    -- A student cannot apply to the same offer twice.
    CONSTRAINT uq_student_placement
        UNIQUE (placement_id, student_id)
);


-- ============================================================
-- 9. INDEXES FOR COMMON QUERIES
-- ============================================================

-- Find students by domain and specialisation.
CREATE INDEX idx_students_domain_specialisation
    ON students(domain_id, specialisation_id);


-- Retrieve a student's academic records efficiently.
CREATE INDEX idx_student_courses_student
    ON student_courses(student_id);


-- Retrieve course records for a student up to a given date.
CREATE INDEX idx_student_courses_student_date
    ON student_courses(student_id, completed_at);


-- Find courses and their grade records efficiently.
CREATE INDEX idx_student_courses_course
    ON student_courses(course_id);


-- Retrieve currently open offers efficiently.
CREATE INDEX idx_placement_status_deadline
    ON placement(status, application_deadline);


-- Find filters belonging to an offer.
CREATE INDEX idx_placement_filter_placement
    ON placement_filter(placement_id);


-- Find offers matching a domain.
CREATE INDEX idx_placement_filter_domain
    ON placement_filter(domain_id);


-- Find offers matching a specialisation.
CREATE INDEX idx_placement_filter_specialisation
    ON placement_filter(specialisation_id);


-- Retrieve all applications for a particular placement.
CREATE INDEX idx_placement_student_placement
    ON placement_student(placement_id, applied_at DESC);


-- Retrieve all applications submitted by a student.
CREATE INDEX idx_placement_student_student
    ON placement_student(student_id, applied_at DESC);


COMMIT;
