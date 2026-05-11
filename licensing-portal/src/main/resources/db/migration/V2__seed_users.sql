-- =====================================
-- SEED: INSTITUTIONS
-- =====================================

INSERT INTO institutions (
    id,
    name,
    institution_type,
    registration_number,
    email,
    phone_number,
    address
) VALUES (
             'INST-001',
             'Bank of Kigali',
             'COMMERCIAL_BANK',
             'REG-001',
             'info@bk.rw',
             '0788000000',
             'Kigali, Rwanda'
         );

-- =====================================
-- SEED: USERS
-- =====================================

-- ADMIN (No institution - system level user)
INSERT INTO users (
    id,
    email,
    password,
    first_name,
    last_name,
    role,
    institution_id,
    active,
    created_at
) VALUES (
             'USER-001',
             'admin@nbr.rw',
             '$2a$12$qiMNNvaQXyzheDBJBTQc3OU4pFLxSbPxxqbhciAm88EKkwNYMP0M6',
             'System',
             'Administrator',
             'ADMIN',
             NULL,
             TRUE,
             CURRENT_TIMESTAMP
         );

-- APPLICANT (belongs to institution)
INSERT INTO users (
    id,
    email,
    password,
    first_name,
    last_name,
    role,
    institution_id,
    active,
    created_at
) VALUES (
             'USER-002',
             'applicant@bk.rw',
             '$2a$12$qiMNNvaQXyzheDBJBTQc3OU4pFLxSbPxxqbhciAm88EKkwNYMP0M6',
             'John',
             'Applicant',
             'APPLICANT',
             'INST-001',
             TRUE,
             CURRENT_TIMESTAMP
         );

-- REVIEWER (institution staff)
INSERT INTO users (
    id,
    email,
    password,
    first_name,
    last_name,
    role,
    institution_id,
    active,
    created_at
) VALUES (
             'USER-003',
             'reviewer@nbr.rw',
             '$2a$12$qiMNNvaQXyzheDBJBTQc3OU4pFLxSbPxxqbhciAm88EKkwNYMP0M6',
             'Grace',
             'Reviewer',
             'REVIEWER',
             NULL,
             TRUE,
             CURRENT_TIMESTAMP
         );

-- COMPLIANCE OFFICER
INSERT INTO users (
    id,
    email,
    password,
    first_name,
    last_name,
    role,
    institution_id,
    active,
    created_at
) VALUES (
             'USER-004',
             'compliance@nbr.rw',
             '$2a$12$qiMNNvaQXyzheDBJBTQc3OU4pFLxSbPxxqbhciAm88EKkwNYMP0M6',
             'Paul',
             'Compliance',
             'COMPLIANCE_OFFICER',
             NULL,
             TRUE,
             CURRENT_TIMESTAMP
         );

-- APPROVER (final decision authority)
INSERT INTO users (
    id,
    email,
    password,
    first_name,
    last_name,
    role,
    institution_id,
    active,
    created_at
) VALUES (
             'USER-005',
             'approver@nbr.rw',
             '$2a$12$qiMNNvaQXyzheDBJBTQc3OU4pFLxSbPxxqbhciAm88EKkwNYMP0M6',
             'Sarah',
             'Approver',
             'APPROVER',
             NULL,
             TRUE,
             CURRENT_TIMESTAMP
         );