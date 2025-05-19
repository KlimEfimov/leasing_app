package ru.bell;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class LeaseCalc {

    private static final BigDecimal MIN_INITIAL_PAYMENT = new BigDecimal("0.1");
    private static final BigDecimal MAX_CAR_PRICE = new BigDecimal("100000000");
    private static final int MAX_LEASE_TERM = 120;
    private static final long MAX_ANNUAL_RATE = 50;

    private BigDecimal carPrice = BigDecimal.ZERO;
    private BigDecimal initialPayment = BigDecimal.ZERO;
    private int leaseTerm = 0;
    private BigDecimal annualRate = BigDecimal.ZERO;

    public LeaseCalc() {
        Scanner scanner = new Scanner(System.in);
        setCarPrice(scanner);
        setInitialPayment(scanner);
        setLeaseTerm(scanner);
        setAnnualRate(scanner);
        scanner.close();
    }


    public void calculate() {
        BigDecimal financeSum = carPrice.subtract(initialPayment).setScale(2, RoundingMode.HALF_UP);
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
        BigDecimal temp = monthlyRate.add(BigDecimal.ONE).pow(leaseTerm);
        BigDecimal annuityCoefficient = monthlyRate.multiply(temp)
                .divide(temp.subtract(BigDecimal.ONE), 10, RoundingMode.HALF_UP);
        BigDecimal monthlyPayment = financeSum.multiply(annuityCoefficient)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPayment = monthlyPayment.multiply(BigDecimal.valueOf(leaseTerm))
                .setScale(2, RoundingMode.HALF_UP);
        System.out.println("Finance Sum: " + financeSum + " ₽");
        System.out.println("Monthly Payment: " + monthlyPayment + " ₽");
        System.out.println("Total Payment: " + totalPayment + " ₽");
        Scanner scanner = new Scanner(System.in);
        System.out.println("Would you like to print the payment schedule? (Y/N)");
        String input = scanner.nextLine();
        if (input.equalsIgnoreCase("y")) printSchedule(carPrice, initialPayment, monthlyPayment, annualRate, leaseTerm);
        scanner.close();
    }

    public static void main(String[] args) {
        LeaseCalc calc = new LeaseCalc();
        calc.calculate();
    }

    private boolean isPositiveNumber(String str) {
        return str.matches("\\d+");
    }

    private boolean isZero(BigDecimal number) {
        return number.compareTo(BigDecimal.ZERO) == 0;
    }

    private void setCarPrice(Scanner scanner) {
        while (carPrice.compareTo(BigDecimal.ZERO) <= 0) {
            String aux;
            System.out.print("Enter car price: ");
            aux = scanner.nextLine();
            if (isPositiveNumber(aux)) carPrice = new BigDecimal(aux);
            else System.out.println("Invalid car price, it should be a positive number.");
            if (carPrice.compareTo(MAX_CAR_PRICE) > 0) {
                System.out.println("Car price exceeds maximum allowed value.");
                carPrice = BigDecimal.ZERO;
            }
            if (isZero(carPrice)) System.out.println("Car price should be greater than zero.");
        }
    }

    private void setInitialPayment(Scanner scanner) {
        String aux;
        while (initialPayment.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.print("Enter initial payment: ");
            aux = scanner.nextLine();
            if (isPositiveNumber(aux)) initialPayment = new BigDecimal(aux);
            else System.out.println("Invalid initial payment, it should be a positive number.");
            if (initialPayment.compareTo(carPrice) >= 0) {
                System.out.println("Initial payment could not be equal or bigger then car price.");
                initialPayment = BigDecimal.ZERO;
            }
            if (initialPayment.compareTo(carPrice.multiply(MIN_INITIAL_PAYMENT)) < 0 && !initialPayment.equals(BigDecimal.ZERO)) {
                System.out.printf("Initial payment should not be less then %d%% of car price.", MIN_INITIAL_PAYMENT.multiply(BigDecimal.valueOf(100)).intValue());
                System.out.println();
                initialPayment = BigDecimal.ZERO;
            }
            if (isZero(initialPayment)) System.out.println("Initial payment should be greater than zero.");
        }
    }

    private void setLeaseTerm(Scanner scanner) {
        String aux;
        while (leaseTerm <= 0) {
            System.out.print("Enter lease term: ");
            aux = scanner.nextLine();
            if (isPositiveNumber(aux)) leaseTerm = Integer.parseInt(aux);
            else System.out.println("Invalid lease term, it should be a positive number.");
            if (leaseTerm > MAX_LEASE_TERM) {
                System.out.println("Lease term exceeds maximum allowed value (" + MAX_LEASE_TERM + " months).");
                leaseTerm = 0;
            }
            if (leaseTerm == 0) System.out.println("Lease term should be greater than zero.");
        }
    }

    private void setAnnualRate(Scanner scanner) {
        String aux;
        while (annualRate.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.print("Enter annual rate: ");
            aux = scanner.nextLine();
            if (isPositiveNumber(aux)) annualRate = new BigDecimal(aux);
            else System.out.println("Invalid annual rate, it should be a positive number.");
            if (annualRate.compareTo(BigDecimal.valueOf(MAX_ANNUAL_RATE)) >= 0) {
                System.out.println("Annual rate should not be bigger than " + MAX_ANNUAL_RATE + "%.");
                annualRate = BigDecimal.ZERO;
            }
            if (isZero(annualRate)) {
                System.out.println("Annual rate should be greater than zero.");
            }
        }
    }

    public static void printSchedule(BigDecimal carPrice,
                                     BigDecimal initialPayment,
                                     BigDecimal monthlyPayment,
                                     BigDecimal annualRate,
                                     int leaseTerm) {

        BigDecimal remainingDebt = carPrice.subtract(initialPayment);
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
        System.out.println("\nГрафик платежей:");
        System.out.println("-------------------------------------------------------");
        System.out.printf("%-7s | %-18s | %-15s%n", "Месяц", "Ежемесячный платеж", "Остаток долга");
        System.out.println("-------------------------------------------------------");

        for (int month = 1; month <= leaseTerm; month++) {
            BigDecimal interest = remainingDebt.multiply(monthlyRate)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal principal = monthlyPayment.subtract(interest)
                    .setScale(2, RoundingMode.HALF_UP);
            if (month == leaseTerm) {
                principal = remainingDebt;
                monthlyPayment = principal.add(interest);
            }

            remainingDebt = remainingDebt.subtract(principal)
                    .setScale(2, RoundingMode.HALF_UP);
            if (remainingDebt.compareTo(BigDecimal.ZERO) < 0) {
                remainingDebt = BigDecimal.ZERO;
            }
            System.out.printf("%-7d | %-18s | %-15s%n",
                    month, monthlyPayment, remainingDebt);
        }
        System.out.println("-------------------------------------------------------");
    }


}
