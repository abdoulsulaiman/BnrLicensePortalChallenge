CREATE TABLE institutions (
                              id TEXT PRIMARY KEY,
                              name TEXT NOT NULL,
                              institution_type TEXT NOT NULL,
                              registration_number TEXT NOT NULL,
                              email TEXT NOT NULL,
                              phone_number TEXT NOT NULL,
                              address TEXT NOT NULL
);

CREATE TABLE users (
                       id TEXT PRIMARY KEY,

                       email TEXT NOT NULL UNIQUE,

                       password TEXT NOT NULL,

                       first_name TEXT NOT NULL,

                       last_name TEXT NOT NULL,

                       role TEXT NOT NULL CHECK (
                           role IN (
                                    'APPLICANT',
                                    'REVIEWER',
                                    'COMPLIANCE_OFFICER',
                                    'APPROVER',
                                    'ADMIN'
                               )
                           ),

                       institution_id TEXT,

                       active BOOLEAN NOT NULL DEFAULT TRUE,

                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT fk_user_institution
                           FOREIGN KEY (institution_id)
                               REFERENCES institutions(id)
);