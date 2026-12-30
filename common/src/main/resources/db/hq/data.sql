-- Only add missing rows on startup so existing data, including edited prices, is preserved.
INSERT INTO parts (part_id, name, part_type, supplier, price)
SELECT * FROM (VALUES
(1, 'Kompressor', 'Mechanik', 'CoolMechanics', 80.00),
(2, 'Temperatursensor', 'Elektro', 'electroStuff', 12.50),
(3, 'Gehäuse', 'Mechanik', 'CoolMechanics', 65.00),
(4, 'Display', 'Elektro', 'electroStuff', 25.00),
(5, 'LED-Beleuchtung', 'Elektro', 'electroStuff', 8.00),
(6, 'Eiswürfelspender', 'Mechanik', 'CoolMechanics', 45.00),
(7, 'WLAN-Modul', 'Elektro', 'electroStuff', 15.00)
) AS seed(part_id, name, part_type, supplier, price)
WHERE NOT EXISTS (SELECT 1 FROM parts p WHERE p.part_id = seed.part_id);

-- Products
INSERT INTO products (product_id, name, production_time_seconds)
SELECT * FROM (VALUES
(1, 'eFridge Basic', 10),
(2, 'eFridge Comfort', 15),
(3, 'eFridge Premium', 20),
(4, 'eFridge Smart', 25),
(5, 'eFridge Deluxe', 30)
) AS seed(product_id, name, production_time_seconds)
WHERE NOT EXISTS (SELECT 1 FROM products p WHERE p.product_id = seed.product_id);

-- Required parts per product
MERGE INTO product_parts KEY(product_id, part_id) VALUES
(1,1), (1,2), (1,3),
(2,1), (2,2), (2,3), (2,4),
(3,1), (3,2), (3,3), (3,4), (3,5),
(4,1), (4,2), (4,3), (4,4), (4,7),
(5,1), (5,2), (5,3), (5,4), (5,6);

-- Customers
INSERT INTO customers (customer_number, name, street, house_number, city, postal_code)
SELECT * FROM (VALUES
(1001, 'Max Müller', 'Hauptstraße', '12', 'Gießen', '35390'),
(1002, 'Anna Schmidt', 'Bahnhofstraße', '5', 'Marburg', '35037'),
(1003, 'Lisa Weber', 'Gartenweg', '8a', 'Frankfurt', '60311')
) AS seed(customer_number, name, street, house_number, city, postal_code)
WHERE NOT EXISTS (SELECT 1 FROM customers c WHERE c.customer_number = seed.customer_number);
