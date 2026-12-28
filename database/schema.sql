-- FaunaCare 360: PostgreSQL Relational Database Schema
-- WARNING: This is a destructive development bootstrap script. It drops all
-- objects in public before recreating them. Back up data before running it.
DROP SCHEMA IF EXISTS public CASCADE;
CREATE SCHEMA public;

-- 1. Users & Staff Accounts
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role VARCHAR(30) NOT NULL CHECK (role IN ('ADMINISTRATOR', 'VETERINARY', 'CARETAKER')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP WITH TIME ZONE
);

-- 2. Species Registry
CREATE TABLE species (
    species_id SERIAL PRIMARY KEY,
    common_name VARCHAR(100) UNIQUE NOT NULL,
    scientific_name VARCHAR(120) UNIQUE NOT NULL,
    conservation_status VARCHAR(50) DEFAULT 'Least Concern',
    dietary_class VARCHAR(50) DEFAULT 'Omnivore',
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 3. Enclosures
CREATE TABLE enclosures (
    enclosure_id SERIAL PRIMARY KEY,
    enclosure_code VARCHAR(30) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    enclosure_type VARCHAR(50) NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    location_zone VARCHAR(50) NOT NULL
);

-- 4. Animals
CREATE TABLE animals (
    animal_id SERIAL PRIMARY KEY,
    identifier_code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(80) NOT NULL,
    species_id INT NOT NULL REFERENCES species(species_id),
    sex VARCHAR(10) CHECK (sex IN ('MALE', 'FEMALE', 'UNKNOWN')),
    date_of_birth DATE,
    arrival_date DATE NOT NULL DEFAULT CURRENT_DATE,
    microchip_number VARCHAR(80) UNIQUE,
    enclosure_id INT REFERENCES enclosures(enclosure_id),
    health_status VARCHAR(30) NOT NULL DEFAULT 'HEALTHY' 
        CHECK (health_status IN ('HEALTHY', 'MONITORING', 'UNDER_TREATMENT', 'CRITICAL', 'QUARANTINE')),
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    special_notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 5. Medicines & Inventory
CREATE TABLE medicines (
    medicine_id SERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    category VARCHAR(50) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    current_stock NUMERIC(10, 2) NOT NULL DEFAULT 0.0 CHECK (current_stock >= 0 AND current_stock <= 200),
    reorder_threshold NUMERIC(10, 2) NOT NULL DEFAULT 10.0 CHECK (reorder_threshold >= 0),
    storage_conditions VARCHAR(100),
    unit_cost NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (unit_cost >= 0)
);

CREATE TABLE inventory_transactions (
    transaction_id SERIAL PRIMARY KEY,
    medicine_id INT NOT NULL REFERENCES medicines(medicine_id),
    transaction_type VARCHAR(20) NOT NULL CHECK (transaction_type IN ('RESTOCK', 'DISPENSED', 'ADJUSTMENT', 'EXPIRED')),
    quantity_changed NUMERIC(10, 2) NOT NULL,
    resulting_balance NUMERIC(10, 2) NOT NULL CHECK (resulting_balance >= 0 AND resulting_balance <= 200),
    responsible_user_id INT NOT NULL REFERENCES users(user_id),
    reason TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 6. Medical Examinations
CREATE TABLE medical_examinations (
    exam_id SERIAL PRIMARY KEY,
    animal_id INT NOT NULL REFERENCES animals(animal_id),
    veterinarian_id INT NOT NULL REFERENCES users(user_id),
    exam_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    symptoms TEXT NOT NULL,
    clinical_observations TEXT NOT NULL,
    diagnosis TEXT NOT NULL,
    treatment_plan TEXT NOT NULL,
    assigned_health_status VARCHAR(30) NOT NULL
);

-- 7. Prescriptions
CREATE TABLE prescriptions (
    prescription_id SERIAL PRIMARY KEY,
    animal_id INT NOT NULL REFERENCES animals(animal_id),
    veterinarian_id INT NOT NULL REFERENCES users(user_id),
    medicine_id INT NOT NULL REFERENCES medicines(medicine_id),
    dosage VARCHAR(100) NOT NULL,
    route VARCHAR(50) NOT NULL,
    frequency VARCHAR(100) NOT NULL,
    duration_days INT NOT NULL CHECK (duration_days > 0),
    quantity_prescribed NUMERIC(10, 2) NOT NULL CHECK (quantity_prescribed > 0),
    quantity_dispensed NUMERIC(10, 2) NOT NULL DEFAULT 0.0 CHECK (quantity_dispensed >= 0),
    instructions TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 8. Veterinary Appointments & Follow-ups
CREATE TABLE appointments (
    appointment_id SERIAL PRIMARY KEY,
    animal_id INT NOT NULL REFERENCES animals(animal_id),
    veterinarian_id INT NOT NULL REFERENCES users(user_id),
    scheduled_date DATE NOT NULL,
    reason TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED', 'MISSED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 9. Care Tasks & Assignments
CREATE TABLE care_tasks (
    task_id SERIAL PRIMARY KEY,
    animal_id INT NOT NULL REFERENCES animals(animal_id),
    assigned_caretaker_id INT REFERENCES users(user_id),
    task_type VARCHAR(50) NOT NULL CHECK (task_type IN ('FEEDING', 'ENCLOSURE_CLEANING', 'OBSERVATION', 'MEDICATION_ADMIN', 'ROUTINE_CHECK')),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    scheduled_for DATE NOT NULL,
    instructions TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED')),
    completion_notes TEXT,
    completed_at TIMESTAMP WITH TIME ZONE
);

-- 10. Feeding Records
CREATE TABLE feeding_records (
    record_id SERIAL PRIMARY KEY,
    animal_id INT NOT NULL REFERENCES animals(animal_id),
    caretaker_id INT NOT NULL REFERENCES users(user_id),
    feeding_time TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    food_item VARCHAR(100) NOT NULL,
    quantity NUMERIC(8, 2) NOT NULL CHECK (quantity > 0),
    unit VARCHAR(30) NOT NULL,
    appetite_status VARCHAR(50) NOT NULL CHECK (appetite_status IN ('NORMAL', 'INCREASED', 'REDUCED', 'REFUSED')),
    notes TEXT
);

-- 11. Caretaker Animal Observations
CREATE TABLE animal_observations (
    observation_id SERIAL PRIMARY KEY,
    animal_id INT NOT NULL REFERENCES animals(animal_id),
    caretaker_id INT NOT NULL REFERENCES users(user_id),
    observation_time TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    category VARCHAR(50) NOT NULL CHECK (category IN ('BEHAVIOR', 'APPETITE', 'MOBILITY', 'INJURY', 'STOOL_URINE', 'OTHER')),
    description TEXT NOT NULL,
    is_urgent BOOLEAN NOT NULL DEFAULT FALSE,
    reviewed_by_vet INT REFERENCES users(user_id),
    review_notes TEXT
);

-- 12. System Audit Logs
CREATE TABLE audit_logs (
    log_id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(user_id),
    action_type VARCHAR(50) NOT NULL,
    entity_name VARCHAR(50) NOT NULL,
    entity_id VARCHAR(50),
    description TEXT NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Performance Indexes
CREATE INDEX idx_animals_enclosure ON animals(enclosure_id);
CREATE INDEX idx_animals_species ON animals(species_id);
CREATE INDEX idx_animals_ident ON animals(identifier_code);
CREATE INDEX idx_prescriptions_animal ON prescriptions(animal_id);
CREATE INDEX idx_care_tasks_date ON care_tasks(scheduled_for, status);
CREATE INDEX idx_inv_tx_med ON inventory_transactions(medicine_id);
