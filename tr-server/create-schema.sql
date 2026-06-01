-- Run while connected to the "tr-db" database.
-- After running this file, run seeds.sql to import the tournament data.

CREATE TABLE IF NOT EXISTS players (
    id UUID PRIMARY KEY,
    tag VARCHAR(255),
    first_name VARCHAR(255),
    last_name VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS tournaments (
    id UUID PRIMARY KEY,
    name VARCHAR(255),
    date DATE,
    type VARCHAR(255) CHECK (type IN ('MAJOR', 'PREMIER'))
);

CREATE TABLE IF NOT EXISTS results (
    id UUID PRIMARY KEY,
    player_id UUID REFERENCES players(id),
    tournament_id UUID REFERENCES tournaments(id),
    placement INTEGER NOT NULL,
    points INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_results_player_id
    ON results(player_id);

CREATE INDEX IF NOT EXISTS idx_results_tournament_id
    ON results(tournament_id);
