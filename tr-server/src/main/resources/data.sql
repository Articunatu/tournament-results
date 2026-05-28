-- Sample seed data for development (H2)
-- Players
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'alpha', 'Alice', 'Anders');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'bravo', 'Bob', 'Brown');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'charlie', 'Carol', 'Clark');

-- Tournaments
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Spring Open', '2024-03-10', 'MAJOR');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Summer Classic', '2024-07-21', 'PREMIER');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Autumn Cup', '2023-10-05', 'MAJOR');

-- Results (link players to tournaments)
INSERT INTO results(id, player_id, tournament_id, placement)
SELECT RANDOM_UUID(), p.id, t.id, 1 FROM players p, tournaments t WHERE p.tag='alpha' AND t.name='Spring Open';
INSERT INTO results(id, player_id, tournament_id, placement)
SELECT RANDOM_UUID(), p.id, t.id, 3 FROM players p, tournaments t WHERE p.tag='alpha' AND t.name='Summer Classic';
INSERT INTO results(id, player_id, tournament_id, placement)
SELECT RANDOM_UUID(), p.id, t.id, 2 FROM players p, tournaments t WHERE p.tag='bravo' AND t.name='Spring Open';
INSERT INTO results(id, player_id, tournament_id, placement)
SELECT RANDOM_UUID(), p.id, t.id, 5 FROM players p, tournaments t WHERE p.tag='charlie' AND t.name='Autumn Cup';
