-- Run while connected to the "tr-db" database.
-- This permanently removes all imported tournament data.

DROP TABLE IF EXISTS results;
DROP TABLE IF EXISTS tournaments;
DROP TABLE IF EXISTS players;
