CREATE TABLE IF NOT EXISTS factories (
    factory_id VARCHAR(10) PRIMARY KEY,
    location VARCHAR(100) NOT NULL,
    productivity_factor DECIMAL(4,2) NOT NULL,
    cost_per_production_second DECIMAL(10,2) NOT NULL
);