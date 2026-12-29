-- Factura demo. Se inserta una sola vez: las facturas reales y su numeración sobreviven a los reinicios.
INSERT INTO tbl_invoices (id, number_invoice, description, customer_id, create_at, state)
SELECT 1, '0001', 'invoice office items', 1, DATE '2018-09-05', 'CREATED'
WHERE NOT EXISTS (SELECT 1 FROM tbl_invoices WHERE id = 1);

INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price)
SELECT id, invoice_id, product_id, quantity, price
FROM (VALUES (1, 1, 1, 1, 178.89),
             (2, 1, 2, 2, 12.5),
             (3, 1, 3, 1, 40.06)) AS demo (id, invoice_id, product_id, quantity, price)
WHERE NOT EXISTS (SELECT 1 FROM tbl_invoice_items WHERE invoice_id = 1);
