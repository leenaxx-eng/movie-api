-- ======================
-- 🎭 GENRE TABLE
-- ======================
CREATE TABLE IF NOT EXISTS genre (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

-- ======================
-- 🎬 ACTOR TABLE
-- ======================
CREATE TABLE IF NOT EXISTS actor (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    birth_date TEXT
);

-- ======================
-- 🎞 MOVIE TABLE
-- ======================
CREATE TABLE IF NOT EXISTS movie (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    release_year INTEGER,
    duration INTEGER
);

-- ======================
-- 🔗 MOVIE_GENRES RELATION
-- ======================
CREATE TABLE IF NOT EXISTS movie_genres (
    movie_id INTEGER NOT NULL,
    genres_id INTEGER NOT NULL,
    FOREIGN KEY (movie_id) REFERENCES movie (id) ON DELETE CASCADE,
    FOREIGN KEY (genres_id) REFERENCES genre (id) ON DELETE CASCADE,
    PRIMARY KEY (movie_id, genres_id)
);

-- ======================
-- 👥 MOVIE_ACTORS RELATION
-- ======================
CREATE TABLE IF NOT EXISTS movie_actors (
    movie_id INTEGER NOT NULL,
    actors_id INTEGER NOT NULL,
    FOREIGN KEY (movie_id) REFERENCES movie (id) ON DELETE CASCADE,
    FOREIGN KEY (actors_id) REFERENCES actor (id) ON DELETE CASCADE,
    PRIMARY KEY (movie_id, actors_id)
);

