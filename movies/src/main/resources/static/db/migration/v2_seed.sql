INSERT INTO movies(title,director,imdb_rating,type)
VALUES ('Inception','Christopher Nolan',8.8,'movie')
ON CONFLICT DO NOTHING;
