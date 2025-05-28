package ru.bell.hw1.services;

import ru.bell.hw1.LeasingConsoleApp;
import ru.bell.hw1.entities.*;
import ru.bell.hw1.menus.ClientMenu;
import ru.bell.hw1.repositories.CarRepository;
import ru.bell.hw1.repositories.ClientRepository;
import ru.bell.hw1.repositories.ContractRepository;
import ru.bell.hw1.util.Constants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class ContractService {
    private final ContractRepository contractRepository = new ContractRepository();
    private final CarRepository carRepository = new CarRepository();
    private final ClientRepository clientRepository = new ClientRepository();
    private final Scanner scanner = new Scanner(System.in);

    private List<Car> cars = null;
    private List<Client> clients = null;
    private List<LeasingContract> contracts = null;
    private  List<String> contractsNames = null;
    private volatile boolean isDataLoading = false;

    public CompletableFuture<Void> loadData() {
        if (isDataLoading) {
            return CompletableFuture.completedFuture(null);
        }
        isDataLoading = true;
        return CompletableFuture.allOf(
                contractRepository.getEntities()
                        .thenAccept(loadedContracts -> contracts = loadedContracts),
                contractRepository.getCachedContractNames()
                        .thenAccept(loadedContractNames -> contractsNames = loadedContractNames),
                carRepository.getEntities()
                        .thenAccept(loadedCars -> cars = loadedCars),
                clientRepository.getEntities()
                        .thenAccept(loadedClients -> clients = loadedClients)
        ).whenComplete((res, ex) -> isDataLoading = false);
    }

    public boolean isDataLoading() {
        return isDataLoading;
    }

    public void createContract() {
        LeasingContract contract = new LeasingContract();
        contract.setId(findLastContract() + 1);
        contract.setClient(requestClient());
        contract.setCar(requestCar());
        contract.setLeaseTerm(requestLeaseTerm());
        contract.setInitialPayment(requestInitialPayment(contract.getCar().getPrice()));
        contract.setAnnualRate(requestAnnualRate());
        contract.setStatus(ContractStatus.ACTIVE);
        contract.setPayments(generatePayments(contract));
        setCarStatusToLeased(contract.getCar().getVin());
        carRepository.setEntities(cars);
        contractRepository.setEntity(contract);
        System.out.println("Договор создан!");
        System.out.println("Номер: " + generateFileName(contract.getId()));
        System.out.println("График платежей (аннуитет): " + contract.getPayments().getFirst().getAmount() + "₽/мес.");
    }

    public void listActiveContracts() {
        System.out.println("\nАктивные договоры: ");
        List<LeasingContract> activeContracts = contracts.stream()
                .filter(c -> c.getStatus() == ContractStatus.ACTIVE)
                .collect(Collectors.toList());
        contractsLookup(activeContracts);
    }

    public void historyByClient() {
        Client client = requestClient();
        List<LeasingContract> clientContracts = contracts.stream()
                .filter(c -> c.getClient().equals(client))
                .collect(Collectors.toList());
        if (!clientContracts.isEmpty()) {
            System.out.println("\nДоговоры клиента " + client.getName() + ": ");
            contractsLookup(clientContracts);
        } else System.out.println("Для указанного клиента нет заключенных договоров.");
    }

    private void contractsLookup(List<LeasingContract> contracts) {
        for (int i = 0; i < contracts.size(); i++) System.out.println((i + 1) + ". " + contracts.get(i).toShortString());
        int choice = -1;
        while (choice != 0) {
            System.out.println("Укажите номер контракта для просмотра подробной информации или 0 для возврата.");
            choice = LeasingConsoleApp.readUserChoice();
            if (choice == 0) return;
            if (choice > contracts.size() || choice == -1) System.out.println("Введите номер одного из указанных договоров");
            else {
                System.out.println(contracts.get(choice - 1));
            }
        }
    }

    public long findLastContract() {
        if (contractsNames.isEmpty()) return 0;
        else {
            String lastContractName = contractsNames.getLast().replaceAll(".json", "");
            while (lastContractName.charAt(0) == '0') lastContractName = lastContractName.substring(1);
            return Long.parseLong(lastContractName);
        }
    }

    public static String generateFileName(long contractId) {
        StringBuilder sb = new StringBuilder(contractId + "");
        while (sb.length() < 5) sb.insert(0, "0");
        return sb.toString();
    }

    private Client requestClient() {
        Client client = null;
        ClientMenu clientMenu = new ClientMenu();
        while (client == null) {
            client = clientMenu.showClientSearchMenuForContracts();
        }
        return client;
    }

    private Car requestCar() {
        List<Car> availableCars = cars.stream().filter(car -> car.getStatus() == CarStatus.AVAILABLE).collect(Collectors.toList());
        System.out.println("Доступны следующие автомобили: ");
        for (int i = 1; i <= availableCars.size(); i++) System.out.println(i + ". " + availableCars.get(i - 1));
        int carChoice = requestAvailableCar(availableCars.size());
        return availableCars.get(carChoice - 1);
    }

    private int requestAvailableCar(int last) {
        int choice = -1;
        while (choice == -1) {
            System.out.println("Выберите номер автомобиля: ");
            choice = LeasingConsoleApp.readUserChoice();
            if (choice < 1 || choice > last) {
                System.out.println("Неверный ввод, введите номер из списка");
                choice = -1;
            }
        }
        return choice;
    }

    private int requestLeaseTerm() {
        int term = -1;
        while (term == -1) {
            System.out.println("Срок (мес.): ");
            term = LeasingConsoleApp.readUserChoice();
            if (term < Constants.MIN_LEASE_TERM || term > Constants.MAX_LEASE_TERM) {
                System.out.println("Некорректный срок.");
                term = -1;
            }
        }
        return term;
    }

    private BigDecimal requestInitialPayment(BigDecimal carPrice) {
        BigDecimal initialPayment = BigDecimal.valueOf(-1);
        String input;
        while (initialPayment.equals(BigDecimal.valueOf(-1))) {
            System.out.println("Первоначальный взнос: ");
            input = scanner.nextLine();
            if (!input.matches(Constants.POSITIVE_BIGDECIMAL)) System.out.println("Неверный ввод, введите положительное число.");
            else {
                initialPayment = new BigDecimal(input);
                if (initialPayment.compareTo(carPrice) >= 0) {
                    System.out.println("Неверный ввод, первоначальный взнос не может быть выше цены автомобиля.");
                    initialPayment = BigDecimal.valueOf(-1);
                } else {
                    if (initialPayment.compareTo(carPrice.multiply(Constants.MIN_INITIAL_PAYMENT)) < 0) {
                        System.out.printf("Первоначальный взнос не может быть меньше %d%% цены автомобиля.\n", Constants.MIN_INITIAL_PAYMENT.multiply(BigDecimal.valueOf(100)).intValue());
                        initialPayment = BigDecimal.valueOf(-1);
                    }
                }
            }
        }
        return initialPayment;
    }

    private BigDecimal requestAnnualRate() {
        BigDecimal annualRate = BigDecimal.valueOf(-1);
        String input;
        while (annualRate.equals(BigDecimal.valueOf(-1))) {
            System.out.println("Процентная ставка: ");
            input = scanner.nextLine();
            if (!input.matches(Constants.POSITIVE_BIGDECIMAL)) System.out.println("Неверный ввод, введите положительное число.");
            else {
                annualRate = new BigDecimal(input);
                if (annualRate.compareTo(BigDecimal.valueOf(Constants.MAX_ANNUAL_RATE)) > 0) {
                    System.out.println("Процентная ставка не может быть больше " + Constants.MAX_ANNUAL_RATE + "%.");
                    annualRate = BigDecimal.valueOf(-1);
                }
                if (annualRate.equals(BigDecimal.ZERO)) {
                    System.out.println("Процентная ставка должна быть больше 0.");
                    annualRate = BigDecimal.valueOf(-1);
                }
            }
        }
        return annualRate;
    }

    private List<Payment> generatePayments(LeasingContract contract) {
        List<Payment> payments = new ArrayList<>();
        BigDecimal carPrice = contract.getCar().getPrice();
        BigDecimal loanAmount = carPrice.subtract(contract.getInitialPayment());
        BigDecimal monthlyRate = contract.getAnnualRate()
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal pow = onePlusRate.pow(contract.getLeaseTerm());
        BigDecimal numerator = monthlyRate.multiply(pow);
        BigDecimal denominator = pow.subtract(BigDecimal.ONE);
        BigDecimal monthlyPayment = loanAmount
                .multiply(numerator)
                .divide(denominator, 2, RoundingMode.HALF_UP);
        Random random = new Random();
        for (int i = 0; i < contract.getLeaseTerm(); i++) {
            payments.add(new Payment(random.nextLong(1000000, Long.MAX_VALUE), monthlyPayment, PaymentStatus.NOT_PAID));
        }
        return payments;
    }

    private void setCarStatusToLeased(String vin) {
        cars.stream().filter(car -> car.getVin().equals(vin)).forEach(car -> car.setStatus(CarStatus.LEASED));
    }
}