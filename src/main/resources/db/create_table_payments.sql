CREATE TABLE payments (
                          payment_id SERIAL PRIMARY KEY,
                          contract_number VARCHAR(100) NOT NULL,
                          amount DECIMAL(15, 2)
                                                       NOT NULL
                              CHECK (amount > 0),
                          status VARCHAR(10)
                                                       NOT NULL
                              CHECK (status IN ('Оплачен', 'Не оплачен'))
);