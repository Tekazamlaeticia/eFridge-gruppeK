CREATE TABLE IF NOT EXISTS parts (
    part_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    part_type VARCHAR(20) NOT NULL
        CHECK (part_type IN ('Elektro', 'Mechanik')),
    supplier VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    production_time_seconds INT NOT NULL
);

CREATE TABLE IF NOT EXISTS product_parts (
    product_id INT NOT NULL,
    part_id INT NOT NULL,

    PRIMARY KEY (product_id, part_id),

    FOREIGN KEY (product_id)
        REFERENCES products(product_id),

    FOREIGN KEY (part_id)
        REFERENCES parts(part_id)
);

CREATE TABLE IF NOT EXISTS customers (
    customer_number INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    street VARCHAR(100),
    house_number VARCHAR(10),
    city VARCHAR(100),
    postal_code VARCHAR(10)
);