package ru.bell.hw1.entities;

import ru.bell.hw1.services.ContractService;

import java.math.BigDecimal;
import java.util.List;

public class LeasingContract {

    private long id;
    private Car car;
    private Client client;
    private int leaseTerm;
    private BigDecimal initialPayment;
    private BigDecimal annualRate;
    private ContractStatus status;
    private List<Payment> payments;

    public LeasingContract() {}

    public LeasingContract(long id, Car car, Client client, int leaseTerm, BigDecimal initialPayment, BigDecimal annualRate, ContractStatus status, List<Payment> payments) {
        this.id = id;
        this.car = car;
        this.client = client;
        this.leaseTerm = leaseTerm;
        this.initialPayment = initialPayment;
        this.annualRate = annualRate;
        this.status = status;
        this.payments = payments;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public int getLeaseTerm() {
        return leaseTerm;
    }

    public void setLeaseTerm(int leaseTerm) {
        this.leaseTerm = leaseTerm;
    }

    public BigDecimal getInitialPayment() {
        return initialPayment;
    }

    public void setInitialPayment(BigDecimal initialPayment) {
        this.initialPayment = initialPayment;
    }

    public BigDecimal getAnnualRate() {
        return annualRate;
    }

    public void setAnnualRate(BigDecimal annualRate) {
        this.annualRate = annualRate;
    }

    public ContractStatus getStatus() {
        return status;
    }

    public void setStatus(ContractStatus status) {
        this.status = status;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= payments.size(); i++) {
            sb.append(i).append(". ").append(payments.get(i - 1).getAmount()).append(" ₽ [").append(payments.get(i - 1).getStatus().getDescription()).append("]\n");
        }

        return "=== ДОГОВОР " + ContractService.generateFileName(id) + " ===\n"
                + "Клиент: \nФИО: " + client.getName()
                + "\nID: " + client.getId()
                + "\nТелефон: " + client.getPhone()
                + "\nПаспорт: " + client.getPassport()
                + "\nАвтомобиль: \nМарка: " + car.getBrand()
                + "\nМодель: " + car.getModel()
                + "\nVIN: " + car.getVin()
                + "\nСтоимость: " + car.getPrice() + " ₽"
                + "\nВзнос: " + initialPayment + " ₽"
                + "\nСтавка: " + annualRate + "% годовых"
                + "\nСрок: " + leaseTerm + " мес."
                + "\nПлатежи:\n"
                + sb
                + "Статус: " + status.getDescription();
    }

    public String toShortString() {
        return ContractService.generateFileName(id) + ". ФИО: " + client.getName() + ", VIN: " + car.getVin();
    }
}
