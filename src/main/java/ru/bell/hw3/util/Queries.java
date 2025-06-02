package ru.bell.hw3.util;

public class Queries {
    public static final String CHECK_DB = "SELECT 1 FROM pg_database WHERE datname = 'leasing'";
    public static final String CHECK_TABLE = "SELECT EXISTS (SELECT 1 FROM information_schema.tables " +
            "WHERE table_schema = 'public' AND table_name = ?)";

    public static final String CARS_FIND_ALL = "SELECT * FROM cars";
    public static final String CARS_FIND_ALL_AVAILABLE = "SELECT * FROM cars WHERE status = 'Доступен'";
    public static final String CARS_FIND_BY_VIN = "SELECT * FROM cars WHERE UPPER(vin) = UPPER(?)";
    public static final String CARS_FIND_BY_BRAND = "SELECT * FROM cars WHERE LOWER(brand) LIKE LOWER(?)";
    public static final String CARS_FIND_BY_MODEL = "SELECT * FROM cars WHERE LOWER(model) LIKE LOWER(?)";
    public static final String CARS_FIND_BY_YEAR = "SELECT * FROM cars WHERE manufacture_year = ?";
    public static final String CARS_FIND_BY_STATUS = "SELECT * FROM cars WHERE status = ?";
    public static final String CARS_SAVE_CAR = "INSERT INTO cars (vin, brand, model, manufacture_year, price, status) " +
            "VALUES (?, ?, ?, ?, ?, ?)";
    public static final String CARS_UPDATE_CAR = "UPDATE cars SET brand = ?, model = ?, manufacture_year = ?, price = ?, status = ? " +
            "WHERE vin = ?";

    public static final String CLIENTS_FIND_ALL = "SELECT * FROM clients";
    public static final String CLIENTS_FIND_BY_ID = "SELECT * FROM clients WHERE id = ?";
    public static final String CLIENTS_FIND_BY_NAME = "SELECT * FROM clients WHERE LOWER(full_name) LIKE LOWER(?)";
    public static final String CLIENTS_FIND_BY_PASSPORT = "SELECT * FROM clients WHERE passport_number LIKE (?)";
    public static final String CLIENTS_FIND_BY_PHONE = "SELECT * FROM clients WHERE phone LIKE (?)";
    public static final String CLIENTS_FIND_LAST_ID = "SELECT id FROM clients ORDER BY id DESC LIMIT 1";
    public static final String CLIENTS_SAVE_CLIENT = "INSERT INTO clients (full_name, passport_number, phone) " +
            "VALUES (?, ?, ?)";
    public static final String CLIENTS_UPDATE_CLIENT = "UPDATE clients SET full_name = ?, passport_number = ?, phone = ? " +
            "WHERE id = ?";

    public static final String PAYMENTS_FIND_BY_CONTRACT_ID = "SELECT * FROM payments WHERE contract_number = ?";
    public static final String PAYMENTS_SAVE_PAYMENT = "INSERT INTO payments (contract_number, amount, status) " +
            "VALUES (?, ?, ?)";
    public static final String PAYMENTS_UPDATE_PAYMENT = "UPDATE payments SET contract_number = ?, amount = ?, status = ? " +
            "WHERE payment_id = ?";
    public static final String PAYMENTS_DELETE_PAYMENTS_BY_CONTRACT_ID = "DELETE FROM payments " +
            "WHERE contract_number = ?";

    public static final String FIND_VIN = "SELECT vin FROM cars WHERE vin = ?";
    public static final String FIND_PASSPORT = "SELECT passport_number FROM clients WHERE passport_number = ?";
    public static final String FIND_PHONE = "SELECT phone FROM clients WHERE phone = ?";
}