package ru.bell.menus;

import ru.bell.LeasingConsoleApp;
import ru.bell.entities.ContractStatus;
import ru.bell.entities.LeasingContract;
import ru.bell.entities.Payment;
import ru.bell.entities.PaymentStatus;
import ru.bell.util.Constants;

import java.math.BigDecimal;
import java.util.List;
import java.util.OptionalInt;
import java.util.Scanner;
import java.util.stream.IntStream;

public class PaymentMenu {

    private final Scanner scanner;

    public PaymentMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showPaymentMenu() {
        while (true) {
            System.out.println("\nУправление платежами");
            System.out.println("1. Зарегистрировать платеж");
            System.out.println("2. История платежей по договору");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = LeasingConsoleApp.readUserChoice(scanner);

            switch (choice) {
                case 1 -> registerPayment();
                case 2 -> historyByContract();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    private void registerPayment() {
        LeasingContract contract = ContractMenu.loadContractFromFile(requestContractId());
        if (contract.getStatus() == ContractStatus.CLOSED) System.out.println("Договор закрыт, все платежи по нему произведены.");
        else {
            int index = findCurrentContractPayment(contract);
            Payment currentPayment = contract.getPayments().get(index);
            String formatted = String.format("%,.2f", currentPayment.getAmount()).replace(",", " ");
            System.out.println("Текущий платеж: " + formatted + " ₽ (месяц " + (index + 1) + ")");
            int payed = requestPaymentAmount(currentPayment.getAmount());
            if (payed == 1) {
                contract.getPayments().get(index).setStatus(PaymentStatus.PAID);
                System.out.println("Платеж зачислен!");
                if (index == contract.getLeaseTerm() - 1) {
                    System.out.println("Поздравляем! Все платежи проведены!");
                    contract.setStatus(ContractStatus.CLOSED);
                }
                ContractMenu.saveContractToFile(contract);
            }
        }
    }

    private void historyByContract() {
        LeasingContract contract = ContractMenu.loadContractFromFile(requestContractId());
        List<Payment> payments = contract.getPayments();
        for (int i = 1; i <= payments.size(); i++) {
            System.out.println(i + " месяц - " + payments.get(i - 1));
        }
    }

    private String requestContractId() {
        String contractId = "";
        while (contractId.isEmpty()) {
            System.out.println("Введите номер договора: ");
            long choice = LeasingConsoleApp.readUserChoice(scanner);
            if (choice > 99999) {
                System.out.println("Неверный номер договора.");
            } else {
                contractId = ContractMenu.generateFileName(choice);
                if (!ContractMenu.loadContractsNames().contains(contractId + ".json")) {
                    System.out.println("Договора с таким номером не существует.");
                    contractId = "";
                }
            }
        }
        return contractId;
    }

    private int requestPaymentAmount(BigDecimal requestedAmount) {
        BigDecimal amount = BigDecimal.ZERO;
        String input;
        while (amount.compareTo(requestedAmount) != 0) {
            System.out.println("Введите сумму или 0 для отмены платежа: ");
            input = scanner.nextLine();
            if (!input.matches(Constants.POSITIVE_BIGDECIMAL)) System.out.println("Введите положительное число.");
            else {
                amount = new BigDecimal(input.replaceAll(",", "."));
                if (amount.equals(BigDecimal.ZERO)) return 0;
                if (amount.compareTo(requestedAmount) != 0) System.out.println("Внесите требуемую сумму.");
            }
        }
        return 1;
    }

    private int findCurrentContractPayment(LeasingContract contract) {
        List<Payment> payments = contract.getPayments();
        OptionalInt index = IntStream.range(0, payments.size())
                .filter(i -> payments.get(i).getStatus() == PaymentStatus.NOT_PAID)
                .findFirst();
        return index.orElse(-1);
    }
}
