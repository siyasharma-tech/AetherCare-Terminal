-- AetherCare console project (Java + MySQL)
-- WARNING: this script DROPS and re-creates the aethercare database.
-- Run it once in MySQL Workbench, then run seed.sql.

DROP DATABASE IF EXISTS aethercare;
CREATE DATABASE aethercare CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE aethercare;

CREATE TABLE patients (
    id          BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(30)  NOT NULL UNIQUE,
    password    VARCHAR(100) COLLATE utf8mb4_bin NOT NULL,   -- case-sensitive
    full_name   VARCHAR(120) NOT NULL,
    age         SMALLINT UNSIGNED NOT NULL,
    phone       VARCHAR(15)  NOT NULL,
    email       VARCHAR(254) NOT NULL,
    blood_group VARCHAR(3)   NOT NULL
) ENGINE=InnoDB;

CREATE TABLE doctors (
    id               BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username         VARCHAR(30)  NOT NULL UNIQUE,
    password         VARCHAR(100) COLLATE utf8mb4_bin NOT NULL,
    full_name        VARCHAR(120) NOT NULL,
    specialty        VARCHAR(100) NOT NULL,
    experience_years SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    fee              DECIMAL(10, 2) NOT NULL DEFAULT 0,
    rating           DECIMAL(2, 1)  NOT NULL DEFAULT 0,
    available        BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE admins (
    id        BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(30)  NOT NULL UNIQUE,
    password  VARCHAR(100) COLLATE utf8mb4_bin NOT NULL,
    full_name VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

-- A doctor's regular times. They repeat every day.
CREATE TABLE doctor_slots (
    doctor_id BIGINT NOT NULL,
    slot_time TIME   NOT NULL,
    PRIMARY KEY (doctor_id, slot_time),
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE appointments (
    id               BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    patient_id       BIGINT NOT NULL,
    doctor_id        BIGINT NOT NULL,
    appointment_date DATE   NOT NULL,
    appointment_time TIME   NOT NULL,
    reason           VARCHAR(300) NOT NULL,
    status           ENUM('Confirmed', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Confirmed',
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at     TIMESTAMP NULL DEFAULT NULL,

    -- 1 while the slot is held (Confirmed or Completed), NULL once Cancelled.
    -- MySQL allows many NULLs in a UNIQUE index, so a cancelled slot is free
    -- again while the appointment row stays as history.
    slot_held TINYINT GENERATED ALWAYS AS (
        CASE WHEN status = 'Cancelled' THEN NULL ELSE 1 END
    ) STORED,
    UNIQUE KEY uq_held_doctor_slot (doctor_id, appointment_date, appointment_time, slot_held),
    KEY ix_patient_appointments (patient_id, appointment_date, appointment_time),
    FOREIGN KEY (patient_id) REFERENCES patients(id),
    FOREIGN KEY (doctor_id)  REFERENCES doctors(id)
) ENGINE=InnoDB;
