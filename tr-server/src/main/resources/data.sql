-- Sample seed data for development (H2)
-- Players
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'alpha', 'Alice', 'Anders');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'bravo', 'Bob', 'Brown');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'charlie', 'Carol', 'Clark');

-- Tournaments
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Spring Open', '2024-03-10', 'MAJOR');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Summer Classic', '2024-07-21', 'PREMIER');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Autumn Cup', '2023-10-05', 'MAJOR');

-- Results (link players to tournaments) with persisted points
-- alpha: Spring Open (MAJOR) placement 1 -> 1000 points
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 1, 1000 FROM players p, tournaments t WHERE p.tag='alpha' AND t.name='Spring Open';
-- alpha: Summer Classic (PREMIER) placement 3 -> 860 points
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 3, 860 FROM players p, tournaments t WHERE p.tag='alpha' AND t.name='Summer Classic';
-- bravo: Spring Open (MAJOR) placement 2 -> 600 points
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 2, 600 FROM players p, tournaments t WHERE p.tag='bravo' AND t.name='Spring Open';
-- charlie: Autumn Cup (MAJOR) placement 5 -> 215 points
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 5, 215 FROM players p, tournaments t WHERE p.tag='charlie' AND t.name='Autumn Cup';
