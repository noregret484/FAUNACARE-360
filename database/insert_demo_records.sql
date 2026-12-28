-- Additional Records Seeding Script
-- Users (Veterinarians)
-- Note: Assuming serial starts at 1
INSERT INTO users (username, password_hash, full_name, email, role) VALUES
('dr_smith', 'hashed_pw_1', 'Dr. Sarah Smith', 's.smith@faunacare.com', 'VETERINARY'),
('dr_kumar', 'hashed_pw_2', 'Dr. Rajesh Kumar', 'r.kumar@faunacare.com', 'VETERINARY'),
('caretaker_jane', 'hashed_pw_3', 'Jane Doe', 'jane.doe@faunacare.com', 'CARETAKER');

-- Animals
INSERT INTO animals (identifier_code, name, species_id, sex, date_of_birth, microchip_number, enclosure_id, health_status) VALUES
('TIG-001', 'Shera', 1, 'MALE', '2018-05-15', 'MC-985001', 1, 'HEALTHY'),
('ELE-001', 'Gajendra', 2, 'MALE', '2010-11-20', 'MC-985002', 2, 'MONITORING'),
('PANDA-001', 'Mochi', 3, 'FEMALE', '2021-02-10', 'MC-985003', 3, 'HEALTHY'),
('PEA-001', 'Mayur', 4, 'MALE', '2022-08-05', 'MC-985004', 3, 'HEALTHY'),
('CROC-001', 'Sobek', 5, 'FEMALE', '2015-03-25', 'MC-985005', 4, 'UNDER_TREATMENT');

-- Medical Examinations (Using subqueries to get correct IDs)
INSERT INTO medical_examinations (animal_id, veterinarian_id, symptoms, clinical_observations, diagnosis, treatment_plan, assigned_health_status) VALUES
((SELECT animal_id FROM animals WHERE identifier_code = 'ELE-001'), (SELECT user_id FROM users WHERE username = 'dr_smith'), 'Slight limp on front left leg', 'Inflammation observed near the foot pad.', 'Minor joint inflammation', 'Apply anti-inflammatory gel and restrict heavy activity for 5 days.', 'MONITORING'),
((SELECT animal_id FROM animals WHERE identifier_code = 'CROC-001'), (SELECT user_id FROM users WHERE username = 'dr_kumar'), 'Loss of appetite and lethargy', 'Minor skin infection on the tail area.', 'Bacterial dermatitis', 'Clean daily and apply topical antibiotic ointment.', 'UNDER_TREATMENT');

-- Appointments
INSERT INTO appointments (animal_id, veterinarian_id, scheduled_date, reason) VALUES
((SELECT animal_id FROM animals WHERE identifier_code = 'TIG-001'), (SELECT user_id FROM users WHERE username = 'dr_smith'), CURRENT_DATE + INTERVAL '2 days', 'Routine annual checkup'),
((SELECT animal_id FROM animals WHERE identifier_code = 'ELE-001'), (SELECT user_id FROM users WHERE username = 'dr_smith'), CURRENT_DATE + INTERVAL '1 day', 'Follow-up on joint inflammation'),
((SELECT animal_id FROM animals WHERE identifier_code = 'CROC-001'), (SELECT user_id FROM users WHERE username = 'dr_kumar'), CURRENT_DATE + INTERVAL '3 days', 'Check tail infection healing progress');
