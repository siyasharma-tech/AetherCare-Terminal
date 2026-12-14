USE aethercare;

-- Demo admin: username admin / password admin123
INSERT IGNORE INTO admins (username, password, full_name)
VALUES ('admin', 'admin123', 'Hospital Admin');

-- Demo doctors: every password is doctor123
INSERT IGNORE INTO doctors (username, password, full_name, specialty, experience_years, fee, rating, available) VALUES
('dr.ananya', 'doctor123', 'Dr. Ananya Sharma', 'Cardiologist',      8, 800, 4.8, TRUE),
('dr.rahul',  'doctor123', 'Dr. Rahul Mehta',   'Dentist',           6, 600, 4.7, TRUE),
('dr.simran', 'doctor123', 'Dr. Simran Kaur',   'Dermatologist',    10, 900, 4.9, FALSE),
('dr.arjun',  'doctor123', 'Dr. Arjun Kapoor',  'General Physician', 7, 500, 4.6, TRUE),
('dr.meera',  'doctor123', 'Dr. Meera Iyer',    'Pediatrician',      9, 700, 4.8, TRUE),
('dr.vikram', 'doctor123', 'Dr. Vikram Singh',  'Orthopedic',       12, 850, 4.7, TRUE);

INSERT IGNORE INTO doctor_slots (doctor_id, slot_time) VALUES
((SELECT id FROM doctors WHERE username = 'dr.ananya'), '10:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.ananya'), '11:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.ananya'), '14:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.ananya'), '16:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.rahul'),  '09:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.rahul'),  '12:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.rahul'),  '15:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.simran'), '11:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.simran'), '13:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.simran'), '17:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.arjun'),  '09:30:00'),
((SELECT id FROM doctors WHERE username = 'dr.arjun'),  '12:30:00'),
((SELECT id FROM doctors WHERE username = 'dr.arjun'),  '16:30:00'),
((SELECT id FROM doctors WHERE username = 'dr.meera'),  '10:30:00'),
((SELECT id FROM doctors WHERE username = 'dr.meera'),  '13:30:00'),
((SELECT id FROM doctors WHERE username = 'dr.meera'),  '17:30:00'),
((SELECT id FROM doctors WHERE username = 'dr.vikram'), '09:00:00'),
((SELECT id FROM doctors WHERE username = 'dr.vikram'), '11:30:00'),
((SELECT id FROM doctors WHERE username = 'dr.vikram'), '15:30:00');
