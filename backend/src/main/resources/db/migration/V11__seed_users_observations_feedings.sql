-- Users
INSERT INTO users (full_name, email, phone, role) VALUES
('Marcus Webb',  'marcus.webb@neonark.io',  '512-555-0101', 'ADMIN'),
('Lysa Tane',    'lysa.tane@neonark.io',    '512-555-0102', 'STAFF'),
('Rael Nyx',     'rael.nyx@neonark.io',     '512-555-0103', 'STAFF'),
('Cora Vane',    'cora.vane@neonark.io',    '512-555-0104', 'STAFF');

-- Observations
-- Creature IDs: 1=Nyx, 2=Emberclaw, 3=Glacior, 4=Boglurker, 5=Skyrend, 6=Abyssion
INSERT INTO observations (creature_id, user_id, notes, observed_at) VALUES
(1, 2, 'Initial intake assessment. Showing signs of territorial behavior. Avoid direct contact.',              NOW() - INTERVAL '10 days'),
(1, 3, 'Follow-up observation: creature has calmed. No further incidents reported this cycle.',               NOW() - INTERVAL '5 days'),
(2, 3, 'Feeding normally. Ambient temperature in sector nominal. Coat shows healthy heat regulation.',        NOW() - INTERVAL '8 days'),
(3, 4, 'Movement sluggish compared to baseline. May be entering a cold-adaptation phase. Monitoring.',       NOW() - INTERVAL '6 days'),
(4, 2, 'Camouflage behavior increasing. Habitat humidity adjusted per protocol. No aggression noted.',        NOW() - INTERVAL '7 days'),
(5, 1, 'Altitude stress assessment complete. Creature is adapting well to sector conditions.',               NOW() - INTERVAL '3 days'),
(6, 2, 'QUARANTINE review: pressure suit required for all staff entering Sector F. Creature stable.',        NOW() - INTERVAL '4 days'),
(6, 3, 'Secondary observation: no change in status. Quarantine protocols remain in effect.',                 NOW() - INTERVAL '1 days'),
(7, 4, 'Vinecaller responding to plant stimuli as expected. No risk indicators observed.',                   NOW() - INTERVAL '9 days'),
(10, 2, 'Crystal resonance detected. Body appears to be growing additional facets. Fascinating.',            NOW() - INTERVAL '2 days');

-- Feeding schedules (feed_time as HH:MM:SS — PostgreSQL TIME type)
-- Creature IDs: 1=Nyx, 2=Emberclaw, 3=Glacior, 4=Boglurker, 5=Skyrend, 6=Abyssion, 7=Vinecaller
INSERT INTO feeding_schedules (creature_id, feed_time, food_type) VALUES
(1,  '08:00:00', 'High-protein raw blend'),
(2,  '08:00:00', 'Thermal-resistant rations'),
(3,  '12:00:00', 'Cold-climate supplement'),
(4,  '14:00:00', 'Swamp organism mix'),
(5,  '08:00:00', 'Aerial protein pack'),
(6,  '18:00:00', 'Deep-pressure formula'),
(7,  '12:00:00', 'Botanical nutrient mix'),
(8,  '14:00:00', 'Plains standard rations'),
(9,  '08:00:00', 'Mineral compound'),
(10, '18:00:00', 'Crystal-mineral supplement');
