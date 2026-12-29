-- Regiones y cliente demo. Se insertan solo con las tablas vacías: los clientes reales y su numeración
-- sobreviven a los reinicios.
INSERT INTO tbl_regions (id, name)
SELECT id, name
FROM (VALUES (1, 'Sudamérica'),
             (2, 'Centroamérica'),
             (3, 'Norteamérica'),
             (4, 'Europa'),
             (5, 'Asia'),
             (6, 'África'),
             (7, 'Oceanía'),
             (8, 'Antártida')) AS demo (id, name)
WHERE NOT EXISTS (SELECT 1 FROM tbl_regions);

INSERT INTO tbl_customers (id, first_name, last_name, email, photo_url, region_id, state)
SELECT 1, 'Andrés', 'Guzmán', 'profesor@bolsadeideas.com', '', 1, 'CREATED'
WHERE NOT EXISTS (SELECT 1 FROM tbl_customers);
