
BEGIN;


INSERT INTO domains
    (program, batch, capacity, qualification)
VALUES
    ('M.Tech Computer Science', '2026', 60, 'B.Tech'),
    ('M.Tech Electronics', '2026', 40, 'B.Tech');


INSERT INTO specialisation
    (code, name, description, year, credits_required)
VALUES
    ('AI', 'Artificial Intelligence',
     'Artificial intelligence and machine learning', 2026, 24),

    ('DS', 'Data Science',
     'Data analytics and statistical learning', 2026, 24),

    ('SYS', 'Computer Systems',
     'Computer architecture and systems', 2026, 24);


INSERT INTO grades (letter_grade, grade_points, comment)
VALUES
    ('A+', 9.00, 'Excellent'),
    ('A', 8.00, 'Very Good'),
    ('B+', 7.00, 'Good'),
    ('B', 6.00, 'Above Average'),
    ('C', 5.00, 'Average'),
    ('F', 0.00, 'Fail');

INSERT INTO courses
    (course_code, name, description, year, term, faculty, credits, capacity)
VALUES
    ('CS501', 'Design and Analysis of Algorithms',
     'Algorithm design and complexity analysis', 2026, 'Semester 1',
     'Computer Science', 4, 60),

    ('CS502', 'Machine Learning',
     'Fundamentals of machine learning', 2026, 'Semester 1',
     'Computer Science', 4, 60),

    ('CS503', 'Computer Networks',
     'Computer networking and communication', 2026, 'Semester 1',
     'Computer Science', 3, 60),

    ('CS504', 'Operating Systems',
     'Operating system concepts', 2026, 'Semester 2',
     'Computer Science', 4, 60);


INSERT INTO departments (name, capacity)
VALUES
    ('Placement', 10),
    ('Computer Science', 30);


INSERT INTO employees
    (first_name, last_name, email, title, department_id)
VALUES
    ('Rohit', 'Sharma', 'rohit.placement@example.test',
     'Placement Officer',
     (SELECT department_id FROM departments
      WHERE name = 'Placement'));



INSERT INTO students
    (roll_number, first_name, last_name, email,
     cgpa, total_credits, graduation_year,
     domain_id, specialisation_id)
VALUES
    ('MT2026001', 'Aarav', 'Mehta', 'aarav@example.test',
     8.09, 11, 2027,
     (SELECT domain_id FROM domains
      WHERE program = 'M.Tech Computer Science'),
     (SELECT specialisation_id FROM specialisation
      WHERE code = 'AI')),

    ('MT2026002', 'Diya', 'Verma', 'diya@example.test',
     7.09, 11, 2027,
     (SELECT domain_id FROM domains
      WHERE program = 'M.Tech Computer Science'),
     (SELECT specialisation_id FROM specialisation
      WHERE code = 'DS')),

    ('MT2026003', 'Kabir', 'Rao', 'kabir@example.test',
     6.36, 11, 2027,
     (SELECT domain_id FROM domains
      WHERE program = 'M.Tech Electronics'),
     (SELECT specialisation_id FROM specialisation
      WHERE code = 'SYS'));


-- ============================================================
-- 8. STUDENT COURSE RECORDS
--
-- Aarav has repeated Algorithms:
-- Attempt 1: C (5 points)
-- Attempt 2: A (8 points)
--
-- The latest-attempt rule should select 8 points.
-- ============================================================

INSERT INTO student_courses
    (student_id, course_id, grade_id, comments,
     completed_at, attempt_number)
VALUES
    -- Aarav: Algorithms, first attempt
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026001'),
        (SELECT course_id FROM courses WHERE course_code = 'CS501'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'C'),
        'First attempt',
        DATE '2026-05-15',
        1
    ),

    -- Aarav: Algorithms, latest attempt
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026001'),
        (SELECT course_id FROM courses WHERE course_code = 'CS501'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'A'),
        'Repeated course; latest attempt',
        DATE '2026-08-15',
        2
    ),

    -- Aarav: Machine Learning
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026001'),
        (SELECT course_id FROM courses WHERE course_code = 'CS502'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'A+'),
        NULL,
        DATE '2026-08-20',
        1
    ),

    -- Aarav: Computer Networks
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026001'),
        (SELECT course_id FROM courses WHERE course_code = 'CS503'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'B+'),
        NULL,
        DATE '2026-08-22',
        1
    ),

    -- Diya: Algorithms
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026002'),
        (SELECT course_id FROM courses WHERE course_code = 'CS501'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'B+'),
        NULL,
        DATE '2026-08-15',
        1
    ),

    -- Diya: Machine Learning
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026002'),
        (SELECT course_id FROM courses WHERE course_code = 'CS502'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'A'),
        NULL,
        DATE '2026-08-20',
        1
    ),

    -- Diya: Computer Networks
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026002'),
        (SELECT course_id FROM courses WHERE course_code = 'CS503'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'B'),
        NULL,
        DATE '2026-08-22',
        1
    ),

    -- Kabir: Algorithms
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026003'),
        (SELECT course_id FROM courses WHERE course_code = 'CS501'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'B'),
        NULL,
        DATE '2026-08-15',
        1
    ),

    -- Kabir: Machine Learning
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026003'),
        (SELECT course_id FROM courses WHERE course_code = 'CS502'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'B+'),
        NULL,
        DATE '2026-08-20',
        1
    ),

    -- Kabir: Computer Networks
    (
        (SELECT student_id FROM students WHERE roll_number = 'MT2026003'),
        (SELECT course_id FROM courses WHERE course_code = 'CS503'),
        (SELECT grade_id FROM grades WHERE letter_grade = 'B'),
        NULL,
        DATE '2026-08-22',
        1
    );


-- ============================================================
-- 9. ORGANISATIONS
-- ============================================================

INSERT INTO organisations (name, address)
VALUES
    ('TechNova Solutions', 'Bengaluru, Karnataka'),
    ('DataBridge Analytics', 'Hyderabad, Telangana');


-- ============================================================
-- 10. PLACEMENT OFFERS
-- ============================================================

INSERT INTO placement
    (organisation_id, profile, description, intake,
     minimum_cgpa, status, application_deadline)
VALUES
    (
        (SELECT id FROM organisations
         WHERE name = 'TechNova Solutions'),
        'Software Development Engineer',
        'Software development and problem solving role',
        5,
        7.00,
        'OPEN',
        TIMESTAMPTZ '2027-01-31 23:59:00+05:30'
    ),

    (
        (SELECT id FROM organisations
         WHERE name = 'DataBridge Analytics'),
        'Data Analyst',
        'Data analysis and machine learning role',
        3,
        8.00,
        'OPEN',
        TIMESTAMPTZ '2027-02-15 23:59:00+05:30'
    ),

    (
        (SELECT id FROM organisations
         WHERE name = 'TechNova Solutions'),
        'Systems Engineer',
        'Systems and infrastructure role',
        4,
        6.00,
        'DRAFT',
        NULL
    );


-- ============================================================
-- 11. PLACEMENT FILTERS
--
-- TechNova SDE: CSE + AI OR CSE + Data Science.
-- DataBridge: CSE + AI OR CSE + Data Science.
-- Systems Engineer: Electronics + Systems.
-- ============================================================

INSERT INTO placement_filter
    (placement_id, domain_id, specialisation_id)
VALUES
    -- TechNova SDE: CSE + AI
    (
        (SELECT id FROM placement
         WHERE profile = 'Software Development Engineer'),
        (SELECT domain_id FROM domains
         WHERE program = 'M.Tech Computer Science'),
        (SELECT specialisation_id FROM specialisation
         WHERE code = 'AI')
    ),

    -- TechNova SDE: CSE + Data Science
    (
        (SELECT id FROM placement
         WHERE profile = 'Software Development Engineer'),
        (SELECT domain_id FROM domains
         WHERE program = 'M.Tech Computer Science'),
        (SELECT specialisation_id FROM specialisation
         WHERE code = 'DS')
    ),

    -- DataBridge: CSE + AI
    (
        (SELECT id FROM placement
         WHERE profile = 'Data Analyst'),
        (SELECT domain_id FROM domains
         WHERE program = 'M.Tech Computer Science'),
        (SELECT specialisation_id FROM specialisation
         WHERE code = 'AI')
    ),

    -- DataBridge: CSE + Data Science
    (
        (SELECT id FROM placement
         WHERE profile = 'Data Analyst'),
        (SELECT domain_id FROM domains
         WHERE program = 'M.Tech Computer Science'),
        (SELECT specialisation_id FROM specialisation
         WHERE code = 'DS')
    ),

    -- Systems Engineer: Electronics + Systems
    (
        (SELECT id FROM placement
         WHERE profile = 'Systems Engineer'),
        (SELECT domain_id FROM domains
         WHERE program = 'M.Tech Electronics'),
        (SELECT specialisation_id FROM specialisation
         WHERE code = 'SYS')
    );


COMMIT;
