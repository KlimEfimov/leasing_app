package ru.bell.hw1.services;

import ru.bell.hw1.LeasingConsoleApp;
import ru.bell.hw1.entities.ContractStatus;
import ru.bell.hw1.entities.LeasingContract;
import ru.bell.hw1.entities.Payment;
import ru.bell.hw1.entities.PaymentStatus;
import ru.bell.hw1.repositories.ContractRepository;
import ru.bell.hw1.util.Constants;

import java.math.BigDecimal;
import java.util.List;
import java.util.OptionalInt;
import java.util.Scanner;
import java.util.stream.IntStream;

public class PaymentService {

    private final ContractRepository contractRepository = new ContractRepository();

    private final Scanner scanner = new Scanner(System.in);

    public void registerPayment() {
        LeasingContract contract = contractRepository.loadContractFromFile(requestContractId());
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
                contractRepository.saveContractToFile(contract);
            }
        }
    }

    public void historyByContract() {
        LeasingContract contract = contractRepository.loadContractFromFile(requestContractId());
        List<Payment> payments = contract.getPayments();
        for (int i = 1; i <= payments.size(); i++) {
            System.out.println(i + " месяц - " + payments.get(i - 1));
        }
    }

    private String requestContractId() {
        String contractId = "";
        while (contractId.isEmpty()) {
            System.out.println("Введите номер договора: ");
            long choice = LeasingConsoleApp.readUserChoice();
            if (choice > 99999) {
                System.out.println("Неверный номер договора.");
            } else {
                contractId = ContractService.generateFileName(choice);
                if (!contractRepository.loadContractsNames().contains(contractId + ".json")) {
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
            input = scanner.nextLine().replaceAll("\\s", "");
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
