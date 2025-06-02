package ru.bell.hw3.entities;

import java.util.Objects;

public class Client {
    long id;
    String name;
    String passport;
    String phone;

    public Client(long id, String name, String passport, String phone) {
        this.id = id;
        this.name = name;
        this.passport = passport;
        this.phone = phone;
    }

    public Client(String name, String passport, String phone) {
        this.name = name;
        this.passport = passport;
        this.phone = phone;
    }

    public Client() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassport() {
        return passport;
    }

    public void setPassport(String passport) {
        this.passport = passport;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return name + ", "
                + passport + ", "
                + phone + ", id: " + id + ".";
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Client client = (Client) o;
        return id == client.id && Objects.equals(name, client.name) && Objects.equals(passport, client.passport) && Objects.equals(phone, client.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, passport, phone);
    }
}