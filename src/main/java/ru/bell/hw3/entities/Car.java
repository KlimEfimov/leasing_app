package ru.bell.hw3.entities;

import java.math.BigDecimal;
import java.util.Objects;

public class Car {

    private String vin;
    private String brand;
    private String model;
    private int year;
    private BigDecimal price;
    private CarStatus status;

    public Car() {}

    public Car(String vin, String brand, String model, int year, BigDecimal price, CarStatus status) {
        this.vin = vin;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.price = price;
        this.status = status;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public CarStatus getStatus() {
        return status;
    }

    public void setStatus(CarStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "[VIN: " + vin + "] "
                + brand + " "
                + model + ", "
                + year + " г. - "
                + price + " ₽ ("
                + status.getDescription() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Car car = (Car) o;
        return year == car.year && Objects.equals(vin, car.vin) && Objects.equals(brand, car.brand) && Objects.equals(model, car.model) && Objects.equals(price, car.price) && status == car.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vin, brand, model, year, price, status);
    }
}