-- Factura demo. Se inserta una sola vez: las facturas reales y su numeración sobreviven a los reinicios.
-- Si se borraran, un evento que Debezium entrega tarde podría confirmar otra factura con el mismo id.
INSERT INTO tbl_invoices (id, number_invoice, description, customer_id, create_at, state)
SELECT 1, '0001', 'invoice office items', 1, DATE '2018-09-05', 'CREATED'
WHERE NOT EXISTS (SELECT 1 FROM tbl_invoices WHERE id = 1);

INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price)
SELECT 1, 1, 1, 1, 178.89 WHERE NOT EXISTS (SELECT 1 FROM tbl_invoice_items WHERE id = 1);
INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price)
SELECT 2, 1, 2, 2, 12.5 WHERE NOT EXISTS (SELECT 1 FROM tbl_invoice_items WHERE id = 2);
INSERT INTO tbl_invoice_items (id, invoice_id, product_id, quantity, price)
SELECT 3, 1, 3, 1, 40.06 WHERE NOT EXISTS (SELECT 1 FROM tbl_invoice_items WHERE id = 3);
