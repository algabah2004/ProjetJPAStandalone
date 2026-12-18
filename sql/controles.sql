SELECT TABLE_SCHEMA AS base, COUNT(*) AS tables_physiques
FROM information_schema.tables
WHERE table_schema IN ('stock', 'client', 'boutique') AND table_type='BASE TABLE'
GROUP BY table_schema ORDER BY table_schema;

SELECT (SELECT COUNT(*) FROM stock.actor) acteurs, (SELECT COUNT(*) FROM stock.film) films,
       (SELECT COUNT(*) FROM stock.inventory) exemplaires, (SELECT COUNT(*) FROM client.customer) clients,
       (SELECT COUNT(*) FROM boutique.store) boutiques, (SELECT COUNT(*) FROM boutique.rental) locations,
       (SELECT COUNT(*) FROM boutique.payment) paiements;

SELECT f.film_id, f.title, l.FID AS dans_vue, l.actors, l.category, t.film_id AS dans_table, t.description
FROM stock.film f LEFT JOIN stock.film_list l ON f.film_id=l.FID
LEFT JOIN stock.film_text t ON f.film_id=t.film_id
WHERE f.title='THIES EN LUMIERE';

SELECT f.title, i.store_id, COUNT(*) AS exemplaires, f.rental_rate
FROM stock.inventory i JOIN stock.film f USING (film_id)
WHERE f.film_id=1 GROUP BY f.film_id, i.store_id ORDER BY i.store_id;

SELECT r.rental_id, i.store_id AS magasin_dvd, s.store_id AS magasin_employe,
       c.store_id AS magasin_client
FROM boutique.rental r JOIN stock.inventory i USING (inventory_id)
JOIN boutique.staff s ON s.staff_id=r.staff_id JOIN client.customer c ON c.customer_id=r.customer_id
WHERE r.rental_id=2;
