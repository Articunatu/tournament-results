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

-- Additional seed data inspired by TournamentResultsDB.xlsx
-- More players
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'delta', 'Diana', 'Dawson');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'echo', 'Evan', 'Edwards');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'foxtrot', 'Fiona', 'Fox');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'golf', 'Gabe', 'Green');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'hotel', 'Hannah', 'Hill');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'india', 'Ian', 'Iverson');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'juliet', 'Jill', 'Jones');
INSERT INTO players(id, tag, first_name, last_name) VALUES (RANDOM_UUID(), 'kilo', 'Kyle', 'King');

-- Additional tournaments
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Winter Invitational', '2023-12-10', 'MAJOR');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'City Championship', '2024-04-15', 'PREMIER');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Charity Cup', '2024-05-05', 'LOCAL');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Open Series 1', '2024-06-12', 'LOCAL');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Open Series 2', '2024-08-09', 'LOCAL');
INSERT INTO tournaments(id, name, date, type) VALUES (RANDOM_UUID(), 'Regional Final', '2024-09-20', 'PREMIER');

-- Results mapping (use SELECT pattern to resolve ids)
-- delta placements
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 4, 360 FROM players p, tournaments t WHERE p.tag='delta' AND t.name='Winter Invitational';
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 2, 600 FROM players p, tournaments t WHERE p.tag='delta' AND t.name='City Championship';

-- echo placements
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 1, 1000 FROM players p, tournaments t WHERE p.tag='echo' AND t.name='Open Series 1';
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 10, 50 FROM players p, tournaments t WHERE p.tag='echo' AND t.name='Regional Final';

-- foxtrot placements
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 3, 860 FROM players p, tournaments t WHERE p.tag='foxtrot' AND t.name='Charity Cup';
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 6, 150 FROM players p, tournaments t WHERE p.tag='foxtrot' AND t.name='Open Series 2';

-- golf placements
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 5, 215 FROM players p, tournaments t WHERE p.tag='golf' AND t.name='Winter Invitational';
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 2, 600 FROM players p, tournaments t WHERE p.tag='golf' AND t.name='Autumn Cup';

-- hotel placements
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 8, 60 FROM players p, tournaments t WHERE p.tag='hotel' AND t.name='City Championship';

-- india placements
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 1, 1000 FROM players p, tournaments t WHERE p.tag='india' AND t.name='Regional Final';

-- juliet placements
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 7, 100 FROM players p, tournaments t WHERE p.tag='juliet' AND t.name='Open Series 2';

-- kilo placements
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 9, 40 FROM players p, tournaments t WHERE p.tag='kilo' AND t.name='Charity Cup';

-- Cross-mixing: ensure multiple players appear in same tournaments
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 2, 600 FROM players p, tournaments t WHERE p.tag='alpha' AND t.name='Winter Invitational';
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 3, 860 FROM players p, tournaments t WHERE p.tag='bravo' AND t.name='Winter Invitational';
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 4, 360 FROM players p, tournaments t WHERE p.tag='charlie' AND t.name='City Championship';

-- A few more combinations to make ranking matrix non-trivial
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 5, 215 FROM players p, tournaments t WHERE p.tag='delta' AND t.name='Open Series 1';
INSERT INTO results(id, player_id, tournament_id, placement, points)
SELECT RANDOM_UUID(), p.id, t.id, 6, 150 FROM players p, tournaments t WHERE p.tag='echo' AND t.name='Open Series 1';

