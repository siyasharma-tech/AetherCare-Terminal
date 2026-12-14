USE aethercare;

-- Demo admin: username admin / password admin123
INSERT IGNORE INTO admins (username, password, full_name)
VALUES ('admin', '18328b3b2e626adc40e33613143a6db2:120fd881819e3187764a37676ddbd5444d79fde5d6693820123054fc11d936df', 'Hospital Admin');

-- Demo doctors: every password is doctor123
INSERT IGNORE INTO doctors (username, password, full_name, specialty, experience_years, fee, rating, available) VALUES
('dr.ananya', 'c993d544614492a0fd2d3d4ba4004603:e4aee289d1692ea7e7a9122e609ae00f3605735b2c9bd8e891c792ad00a5cc74', 'Dr. Ananya Sharma', 'Cardiologist',      8, 800, 4.8, TRUE),
('dr.rahul',  'f66341fb071a3d2829d179528ed99340:bc2fd7fd5396c77a845960c3b0dba106e646fcc68b39bea285ad031351f5079b', 'Dr. Rahul Mehta',   'Dentist',           6, 600, 4.7, TRUE),
('dr.simran', '481a8cacd4412f1065d202e207babe67:fb8a8d873995a7b1d73e6af1e80e84d48e28fed1d5192ba8bd2d204584d75f96', 'Dr. Simran Kaur',   'Dermatologist',    10, 900, 4.9, FALSE),
('dr.arjun',  '5ca1929cce72bc3ebbac849fa64924c5:c5714c1ecfce2778c62562edef889e3ed55ff1d6aeb0f733fa6de2c7c54d12b9', 'Dr. Arjun Kapoor',  'General Physician', 7, 500, 4.6, TRUE),
('dr.meera',  'fe52f711d72022493f95cc8e39e4f3e4:eb9c0fc93df0d7df9c0f2c4aeca9fd3218653300ce198d5516192dbbf212dda7', 'Dr. Meera Iyer',    'Pediatrician',      9, 700, 4.8, TRUE),
('dr.vikram', '3b233596af993a5368b76e3cba993534:7d56c89fba52eaed787292166af18912d45770fc883d6dfa2de384a61d342a3d', 'Dr. Vikram Singh',  'Orthopedic',       12, 850, 4.7, TRUE);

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
