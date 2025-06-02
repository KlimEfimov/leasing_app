package ru.bell.hw3.util;

import java.math.BigDecimal;

public class Constants {
    public static final String CONTRACTS_DIR_PATH = "src/main/resources/data_files/contracts/";
    public static final String DB_PROPERTIES_PATH = "src/main/resources/db/postgresql.properties";
    public static final String DB_CREATE_DB_PATH = "db/create_db.sql";
    public static final String DB_CREATE_TABLE_CARS_PATH = "db/create_table_cars.sql";
    public static final String DB_CREATE_TABLE_CLIENTS_PATH = "db/create_table_clients.sql";
    public static final String DB_CREATE_TABLE_PAYMENTS_PATH = "db/create_table_payments.sql";
    public static final String DB_DROP_TABLES_PATH = "db/drop_tables.sql";

    public static final String POSITIVE_INT = "\\d+";
    public static final String POSITIVE_BIGDECIMAL = "^(\\d+)([.,]\\d{1,2})?$";
    public static final String VIN_REGEX = "[A-Z0-9]{17}";
    public static final String PASSPORT_REGEX = "\\d{10}";
    public static final String PHONE_REGEX = "^\\+\\d{1,3}\\d{10}$";

    public static final int MIN_LEASE_TERM = 2;
    public static final int MAX_LEASE_TERM = 120;
    public static final BigDecimal MIN_INITIAL_PAYMENT = new BigDecimal("0.1");
    public static final int MAX_ANNUAL_RATE = 50;
    public static final int MIN_MANUFACTURING_YEAR = 2000;
    public static final int MAX_MANUFACTURING_YEAR = 2025;

    public static final int threadsQuantity = 4;
}