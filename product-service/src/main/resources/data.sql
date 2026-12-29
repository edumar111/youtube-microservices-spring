-- Catálogo demo. Se inserta solo con las tablas vacías: los productos nuevos, el stock y la numeración
-- sobreviven a los reinicios.
INSERT INTO tbl_categories (id, name)
SELECT id, name
FROM (VALUES (1, 'shoes'),
             (2, 'books'),
             (3, 'electronics')) AS demo (id, name)
WHERE NOT EXISTS (SELECT 1 FROM tbl_categories);

INSERT INTO tbl_products (id, name, description, stock, price, status, create_at, category_id)
SELECT id, name, description, stock, price, 'CREATED', DATE '2018-09-05', category_id
FROM (VALUES (1, 'adidas Cloudfoam Ultimate', 'Zapatilla running CLOUDFOAM ULTIMATE de ADIDAS, color negro', 5, 178.89, 1),
             (2, 'under armour Micro G Assert 7', 'Malla ligera y transpirable con refuerzos de cuero para estabilidad', 4, 12.5, 1),
             (3, 'Spring Boot in Action', 'Craig Walls, autor de Spring in Action', 12, 40.06, 2))
         AS demo (id, name, description, stock, price, category_id)
WHERE NOT EXISTS (SELECT 1 FROM tbl_products);
