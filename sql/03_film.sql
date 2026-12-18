SET NAMES utf8mb4;
-- Une seule insertion. Le français correspond à la clé 5 dans la sauvegarde.
INSERT INTO stock.film (title, description, release_year, language_id, rental_rate)
VALUES ('THIES EN LUMIERE', 'Promenade dans les rues de Thiès au lever du soleil.', 2026, 5, 2.50);
SET @film = LAST_INSERT_ID();

SELECT film_id, title FROM stock.film WHERE film_id = @film;
SELECT FID, title, category, actors FROM stock.film_list WHERE FID = @film;
SELECT film_id, title, description FROM stock.film_text WHERE film_id = @film;
