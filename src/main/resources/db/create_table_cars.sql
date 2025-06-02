CREATE TABLE cars (
                      vin VARCHAR(17) PRIMARY KEY
                          CONSTRAINT vin_format CHECK (vin ~ '^[A-Z0-9]{17}$'),
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    manufacture_year INTEGER
        NOT NULL
        CHECK (manufacture_year BETWEEN 2000 AND 2025),
    price DECIMAL(15, 2)
        NOT NULL
        CHECK (price > 0),
    status VARCHAR(10)
        NOT NULL
        CHECK (status IN ('Доступен', 'В лизинге'))
);

INSERT INTO cars (vin, brand, model, manufacture_year, price, status)
VALUES
    ('XTA21099765432167', 'Lada', 'Vesta', 2023, 850000.00, 'Доступен'),
    ('1G1BL52P7TR115520', 'Ladaa', 'Vestaa', 2001, 100000.00, 'В лизинге'),
    ('XTA21099765432101', 'L', 'V', 2002, 100000.00, 'В лизинге'),
    ('XTA21099765432102', 'L', 'V', 2023, 1000.00, 'В лизинге'),
    ('1G1BL52P7TR115527', 'L', 'V', 2003, 1000.00, 'В лизинге'),
    ('XTA21099765432109', 'Kia', 'Rio', 2015, 400000.00, 'Доступен'),
    ('D1BL52P7TR1155272', 'BMW', 'X5', 2020, 1000000.00, 'В лизинге'),
    ('21099765432101FGH', 'Audi', 'A', 2020, 1000000.00, 'Доступен'),
    ('XTB21099765432101', 'Niva', 'Niva', 2005, 1000000.00, 'В лизинге'),
    ('XTA210990Y2765432', 'Lada', 'Vesta', 2023, 1250000.00, 'Доступен'),
    ('Z94CB41AAGR323020', 'Hyundai', 'Solaris', 2022, 1450000.00, 'В лизинге');