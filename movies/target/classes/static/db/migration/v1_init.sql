CREATE TABLE IF NOT EXISTS movies(
  id BIGSERIAL PRIMARY KEY,
  title TEXT NOT NULL,
  director TEXT,
  imdb_rating DOUBLE PRECISION,
  type TEXT
);
