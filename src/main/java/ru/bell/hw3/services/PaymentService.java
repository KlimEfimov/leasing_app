package ru.bell.hw3.services;

import ru.bell.hw3.entities.*;
import ru.bell.hw3.repositories.ContractRepository;
import ru.bell.hw3.util.Constants;
import ru.bell.hw3.repositories.CarRepository;
import ru.bell.hw3.repositories.PaymentRepository;
import ru.bell.hw3.util.DBConnection;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class PaymentService {
    private final ContractRepository contractRepository = new ContractRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final CarRepository carRepository = new CarRepository(DBConnection.getConnection());
    private final ContractService contractService = new ContractService();
    private final Scanner scanner = new Scanner(System.in);

    private List<LeasingContract> contracts = null;
    private List<String> contractNames = null;
    private List<Payment> payments = null;
    private volatile boolean isDataLoading = false;

    private static final Object monitor = new Object();

    public CompletableFuture<Void> loadData() {
        if (isDataLoading) return CompletableFuture.completedFuture(null);
        isDataLoading = true;
        return CompletableFuture.allOf(
                contractRepository.getEntities()
                        .thenAccept(loadedContracts -> contracts = loadedContracts),
                contractRepository.getCachedContractNames()
                        .thenAccept(names -> contractNames = names)
        ).whenComplete((res, ex) -> isDataLoading = false);
    }

    public boolean isDataLoading() {
        return isDataLoading;
    }

    public void processPayment() {
        new Thread(this::registerPayment).run();
    }

    private void registerPayment() {
        synchronized (monitor) {
            long contractId = requestContractId();
            LeasingContract contract = contracts.stream().filter(c -> c.getId() == contractId).findFirst().get();
            if (contract.getStatus() == ContractStatus.CLOSED) System.out.println("Договор закрыт, все платежи по нему произведены.");
            else {
                payments = paymentRepository
                        .findAllByContractID(ContractService.generateFileName(contractId))
                        .stream()
                        .sorted()
                        .collect(Collectors.toList());
                int index = findCurrentContractPayment();
                if (index == -1) {
                    System.out.println("Платеж не найден.");
                    return;
                }
                Payment currentPayment = payments.get(index);
                String formatted = String.format("%,.2f", currentPayment.getAmount()).replace(",", " ");
                System.out.println("Текущий платеж: " + formatted + " ₽ (месяц " + (index + 1) + ")");
                int payed = requestPaymentAmount(currentPayment.getAmount());
                if (payed == 1) {
                    System.out.println("Платеж зачислен!");
                    currentPayment.setStatus(PaymentStatus.PAID);
                    paymentRepository.updatePayment(currentPayment);
                    if (index == contract.getLeaseTerm() - 1) {
                        System.out.println("Поздравляем! Все платежи проведены!");
                        contract.setStatus(ContractStatus.CLOSED);
                        Car car = contract.getCar();
                        car.setStatus(CarStatus.AVAILABLE);
                        carRepository.updateCar(car);
                    }
                    contractRepository.setEntity(contract);
                }
            }
        }
    }

    public void historyByContract() {
        long contractId = requestContractId();
        List<Payment> payments = paymentRepository
                .findAllByContractID(ContractService.generateFileName(contractId))
                .stream()
                .sorted()
                .toList();
        for (int i = 1; i <= payments.size(); i++) {
            System.out.println(i + " месяц - " + payments.get(i - 1));
        }
    }

    private long requestContractId() {
        long id = 0;
        String stringId;
        while (id == 0) {
            System.out.println("Введите номер договора: ");
            stringId = scanner.nextLine();
            if (stringId.matches(Constants.POSITIVE_INT) && stringId.length() < 6) {
                if (contractNames.contains(stringId + ".json")) {
                    while (stringId.charAt(0) == '0') stringId = stringId.substring(1);
                    id = Long.parseLong(stringId);
                } else System.out.println("Договора с таким номером не существует.");
            } else System.out.println("Неверный номер договора.");
        }
        return id;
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

    private int findCurrentContractPayment() {
        for (int i = 0; i < payments.size(); i++) {
            if (payments.get(i).getStatus() == PaymentStatus.NOT_PAID) return i;
        }
        return -1;
    }
}