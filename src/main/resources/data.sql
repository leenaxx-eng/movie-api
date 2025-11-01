-- GENRES
INSERT INTO genres (id, name) VALUES (1, 'Drama');
INSERT INTO genres (id, name) VALUES (2, 'Action');
INSERT INTO genres (id, name) VALUES (3, 'Sci-Fi');
INSERT INTO genres (id, name) VALUES (4, 'Comedy');
INSERT INTO genres (id, name) VALUES (5, 'Thriller');

-- ACTORS
INSERT INTO actors (id, name, birth_date) VALUES (1, 'Leonardo DiCaprio', '1974-11-11');
INSERT INTO actors (id, name, birth_date) VALUES (2, 'Tom Hardy', '1977-09-15');
INSERT INTO actors (id, name, birth_date) VALUES (3, 'Elliot Page', '1987-02-21');
INSERT INTO actors (id, name, birth_date) VALUES (4, 'Brad Pitt', '1963-12-18');
INSERT INTO actors (id, name, birth_date) VALUES (5, 'Natalie Portman', '1981-06-09');
INSERT INTO actors (id, name, birth_date) VALUES (6, 'Keanu Reeves', '1964-09-02');
INSERT INTO actors (id, name, birth_date) VALUES (7, 'Morgan Freeman', '1937-06-01');
INSERT INTO actors (id, name, birth_date) VALUES (8, 'Scarlett Johansson', '1984-11-22');
INSERT INTO actors (id, name, birth_date) VALUES (9, 'Anne Hathaway', '1982-11-12');
INSERT INTO actors (id, name, birth_date) VALUES (10, 'Matt Damon', '1970-10-08');
INSERT INTO actors (id, name, birth_date) VALUES (11, 'Christian Bale', '1974-01-30');
INSERT INTO actors (id, name, birth_date) VALUES (12, 'Jennifer Lawrence', '1990-08-15');
INSERT INTO actors (id, name, birth_date) VALUES (13, 'Samuel L. Jackson', '1948-12-21');
INSERT INTO actors (id, name, birth_date) VALUES (14, 'Meryl Streep', '1949-06-22');
INSERT INTO actors (id, name, birth_date) VALUES (15, 'Robert Downey Jr.', '1965-04-04');

-- MOVIES
INSERT INTO movies (id, title, release_year, duration) VALUES (1, 'Inception', 2010, 148);
INSERT INTO movies (id, title, release_year, duration) VALUES (2, 'The Dark Knight', 2008, 152);
INSERT INTO movies (id, title, release_year, duration) VALUES (3, 'Interstellar', 2014, 169);
INSERT INTO movies (id, title, release_year, duration) VALUES (4, 'The Matrix', 1999, 136);
INSERT INTO movies (id, title, release_year, duration) VALUES (5, 'The Matrix Reloaded', 2003, 138);
INSERT INTO movies (id, title, release_year, duration) VALUES (6, 'John Wick', 2014, 101);
INSERT INTO movies (id, title, release_year, duration) VALUES (7, 'Fight Club', 1999, 139);
INSERT INTO movies (id, title, release_year, duration) VALUES (8, 'Black Swan', 2010, 108);
INSERT INTO movies (id, title, release_year, duration) VALUES (9, 'The Prestige', 2006, 130);
INSERT INTO movies (id, title, release_year, duration) VALUES (10, 'The Wolf of Wall Street', 2013, 180);
INSERT INTO movies (id, title, release_year, duration) VALUES (11, 'Lucy', 2014, 89);
INSERT INTO movies (id, title, release_year, duration) VALUES (12, 'Avengers', 2012, 143);
INSERT INTO movies (id, title, release_year, duration) VALUES (13, 'Iron Man', 2008, 126);
INSERT INTO movies (id, title, release_year, duration) VALUES (14, 'The Devil Wears Prada', 2006, 109);
INSERT INTO movies (id, title, release_year, duration) VALUES (15, 'The Departed', 2006, 151);
INSERT INTO movies (id, title, release_year, duration) VALUES (16, 'Shutter Island', 2010, 138);
INSERT INTO movies (id, title, release_year, duration) VALUES (17, 'Memento', 2000, 113);
INSERT INTO movies (id, title, release_year, duration) VALUES (18, 'Tenet', 2020, 150);
INSERT INTO movies (id, title, release_year, duration) VALUES (19, 'Hunger Games', 2012, 142);
INSERT INTO movies (id, title, release_year, duration) VALUES (20, 'Se7en', 1995, 127);

-- MOVIE GENRES (movie_id, genre_id)
INSERT INTO movie_genres VALUES (1, 1);
INSERT INTO movie_genres VALUES (1, 2);
INSERT INTO movie_genres VALUES (1, 3);

INSERT INTO movie_genres VALUES (2, 2);
INSERT INTO movie_genres VALUES (2, 5);

INSERT INTO movie_genres VALUES (3, 1);
INSERT INTO movie_genres VALUES (3, 3);

INSERT INTO movie_genres VALUES (4, 2);
INSERT INTO movie_genres VALUES (4, 3);

INSERT INTO movie_genres VALUES (5, 2);
INSERT INTO movie_genres VALUES (6, 2);

INSERT INTO movie_genres VALUES (7, 1);
INSERT INTO movie_genres VALUES (7, 5);

INSERT INTO movie_genres VALUES (8, 1);
INSERT INTO movie_genres VALUES (9, 1);
INSERT INTO movie_genres VALUES (9, 5);

INSERT INTO movie_genres VALUES (10, 1);
INSERT INTO movie_genres VALUES (11, 3);
INSERT INTO movie_genres VALUES (12, 2);
INSERT INTO movie_genres VALUES (13, 2);
INSERT INTO movie_genres VALUES (14, 1);
INSERT INTO movie_genres VALUES (15, 1);
INSERT INTO movie_genres VALUES (16, 1);
INSERT INTO movie_genres VALUES (17, 5);
INSERT INTO movie_genres VALUES (18, 3);
INSERT INTO movie_genres VALUES (19, 1);
INSERT INTO movie_genres VALUES (20, 5);

-- MOVIE ACTORS (movie_id, actor_id)
INSERT INTO movie_actors VALUES (1, 1);
INSERT INTO movie_actors VALUES (1, 2);
INSERT INTO movie_actors VALUES (1, 3);

INSERT INTO movie_actors VALUES (2, 11);
INSERT INTO movie_actors VALUES (2, 13);

INSERT INTO movie_actors VALUES (3, 1);
INSERT INTO movie_actors VALUES (3, 10);

INSERT INTO movie_actors VALUES (4, 6);
INSERT INTO movie_actors VALUES (4, 7);

INSERT INTO movie_actors VALUES (6, 6);
INSERT INTO movie_actors VALUES (7, 4);
INSERT INTO movie_actors VALUES (8, 5);
INSERT INTO movie_actors VALUES (9, 9);
INSERT INTO movie_actors VALUES (9, 11);

INSERT INTO movie_actors VALUES (10, 1);
INSERT INTO movie_actors VALUES (10, 9);

INSERT INTO movie_actors VALUES (11, 8);
INSERT INTO movie_actors VALUES (12, 15);
INSERT INTO movie_actors VALUES (13, 15);
INSERT INTO movie_actors VALUES (14, 14);
INSERT INTO movie_actors VALUES (15, 1);
INSERT INTO movie_actors VALUES (16, 1);
INSERT INTO movie_actors VALUES (17, 11);
INSERT INTO movie_actors VALUES (18, 2);
INSERT INTO movie_actors VALUES (19, 12);
INSERT INTO movie_actors VALUES (20, 4);
