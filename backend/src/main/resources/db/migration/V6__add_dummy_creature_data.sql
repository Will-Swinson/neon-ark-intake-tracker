-- Habitat IDs come from V3 (id=1 Default Habitat) and V5 (ids 2–11).
-- V3:  id=1   Default Habitat     (FOREST)
-- V5:  id=2   Moss Caverns        (FOREST)
--      id=3   Ember Dunes         (DESERT)
--      id=4   Frost Expanse       (DESERT)
--      id=5   Murk Basin          (DESERT)
--      id=6   Sky Peaks           (FOREST)
--      id=7   Abyssal Depths      (OCEAN)
--      id=8   Verdant Wilds       (OCEAN)
--      id=9   Golden Fields       (OCEAN)
--      id=10  Lava Rift           (DESERT)
--      id=11  Crystal Hollows     (FOREST)
INSERT INTO creatures (name, species, danger_level, condition, notes, habitat_id, created_at)
VALUES
('Nyx',         'Void Fox',        'HIGH',   'QUARANTINED', 'Avoid bright light',          2,  NOW()),
('Emberclaw',   'Fire Lynx',       'HIGH',   'STABLE',      'Emits heat constantly',       3,  NOW()),
('Glacior',     'Ice Serpent',     'MEDIUM', 'STABLE',      'Slows movement in cold',      4,  NOW()),
('Boglurker',   'Swamp Beast',     'HIGH',   'STABLE',      'Camouflages in mud',          5,  NOW()),
('Skyrend',     'Mountain Drake',  'HIGH',   'STABLE',      'Prefers high altitude',       6,  NOW()),
('Abyssion',    'Deep Leviathan',  'HIGH',   'QUARANTINED', 'Extreme pressure resistance', 7,  NOW()),
('Vinecaller',  'Jungle Spirit',   'LOW',    'STABLE',      'Communicates via plants',     8,  NOW()),
('Dustrunner',  'Plains Strider',  'LOW',    'STABLE',      'Extremely fast',              9,  NOW()),
('Magmoth',     'Lava Moth',       'MEDIUM', 'STABLE',      'Feeds on molten rock',        10, NOW()),
('Crystara',    'Crystal Golem',   'MEDIUM', 'STABLE',      'Reflective body',             11, NOW()),
('Noctis',      'Shadow Wolf',     'HIGH',   'QUARANTINED', 'Active at night only',        2,  NOW()),
('Blazetail',   'Flame Serpent',   'HIGH',   'STABLE',      'Highly territorial',          3,  NOW()),
('Frostpaw',    'Ice Bear',        'MEDIUM', 'STABLE',      'Thick fur insulation',        4,  NOW()),
('Mireling',    'Swamp Imp',       'LOW',    'STABLE',      'Mischievous behavior',        5,  NOW()),
('Stonehorn',   'Rock Ram',        'LOW',    'STABLE',      'Extremely durable',           6,  NOW()),
('Tidefang',    'Ocean Predator',  'HIGH',   'STABLE',      'Sharp sonar senses',          7,  NOW()),
('Leafling',    'Forest Sprite',   'LOW',    'STABLE',      'Harmless but elusive',        8,  NOW()),
('Sunstrider',  'Golden Elk',      'LOW',    'STABLE',      'Migratory patterns',          9,  NOW()),
('Cinderbeast', 'Volcanic Hound',  'HIGH',   'STABLE',      'Lava-resistant hide',         10, NOW()),
('Gemcrawler',  'Crystal Spider',  'MEDIUM', 'STABLE',      'Spins crystal webs',          11, NOW()),
('Umbra',       'Dark Panther',    'HIGH',   'QUARANTINED', 'Blends into shadows',         2,  NOW()),
('Scorchwing',  'Fire Drake',      'HIGH',   'STABLE',      'Winged flame attacks',        3,  NOW()),
('Iceveil',     'Frost Spirit',    'LOW',    'STABLE',      'Invisible in snowstorms',     4,  NOW()),
('Mudmaw',      'Swamp Croc',      'MEDIUM', 'STABLE',      'Ambush predator',             5,  NOW()),
('Peakwatcher', 'Eagle Titan',     'MEDIUM', 'STABLE',      'Keen eyesight',               6,  NOW());
