package ru.bell.menus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.LeasingConsoleApp;
import ru.bell.entities.*;
import ru.bell.util.Constants;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ContractMenu {

    private final Scanner scanner;

    private final List<LeasingContract> contracts = loadContractsFromFiles();
    private final List<Car> cars = CarMenu.loadCarsFromFile();

    public ContractMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showContractMenu() {
        while (true) {
            System.out.println("\nУправление договорами");
            System.out.println("1. Создать договор");
            System.out.println("2. Активные договоры");
            System.out.println("3. История по клиенту");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = LeasingConsoleApp.readUserChoice(scanner);

            switch (choice) {
                case 1 -> createContract();
                case 2 -> listActiveContracts();
                case 3 -> historyByClient();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    private LeasingContract createContract() {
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
        saveCarsToFile();
        saveContractToFile(contract);
        System.out.println("Договор создан!");
        System.out.println("Номер: " + generateFileName(contract.getId()));
        System.out.println("График платежей (аннуитет): " + contract.getPayments().getFirst().getAmount() + "₽/мес.");
        return contract;
    }

    private void listActiveContracts() {
        System.out.println("\nАктивные договоры: ");
        List<LeasingContract> activeContracts = contracts.stream()
                .filter(c -> c.getStatus() == ContractStatus.ACTIVE)
                .collect(Collectors.toList());
        contractsLookup(activeContracts);
    }

    private void historyByClient() {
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
            choice = LeasingConsoleApp.readUserChoice(scanner);
            if (choice == 0) return;
            if (choice > contracts.size() || choice == -1) System.out.println("Введите номер одного из указанных договоров");
            else {
                System.out.println(contracts.get(choice - 1));
            }
        }
    }

    public static List<String> loadContractsNames() {
        File contractsDir = new File(Constants.CONTRACTS_DIR_PATH);
        return Arrays.stream(Objects.requireNonNull(contractsDir.list()))
                .sorted()
                .toList();
    }

    public static List<LeasingContract> loadContractsFromFiles() {
        Path dir = Paths.get(Constants.CONTRACTS_DIR_PATH);
        ObjectMapper objectMapper = new ObjectMapper();
        List<LeasingContract> contracts = new ArrayList<>();
        try (Stream<Path> fileStream = Files.list(dir)) {
            List<File> files = fileStream.map(Path::toFile).collect(Collectors.toList());
            for (File file : files) {
                LeasingContract leasingContract = objectMapper.readValue(file, LeasingContract.class);
                contracts.add(leasingContract);
            }
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
            e.printStackTrace();
        }
        return contracts;
    }

    public static LeasingContract loadContractFromFile(String contractId) {
        LeasingContract contract = null;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            File file = Paths.get(Constants.CONTRACTS_DIR_PATH + contractId + ".json").toFile();
            contract = objectMapper.readValue(file, LeasingContract.class);
        } catch (IOException e) {
            System.out.println("Ошибка при загрузке: " + e.getMessage());
            e.printStackTrace();
        }
        return contract;
    }

    private static long findLastContract() {
        List<String> contractsNames = loadContractsNames();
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
        ClientSearchService clientSearchService = new ClientSearchService(ClientMenu.loadClientsFromFile(), scanner, new ClientMenu(scanner));
        while (client == null) {
            client = clientSearchService.showSearchMenuForContracts();
        }
        return client;
    }

    private Car requestCar() {
        CarSearchService carSearchService = new CarSearchService(cars, scanner, new CarMenu(scanner));
        List<Car> availableCars = carSearchService.searchByStatus(CarStatus.AVAILABLE);
        System.out.println("Доступны следующие автомобили: ");
        for (int i = 1; i <= availableCars.size(); i++) System.out.println(i + ". " + availableCars.get(i - 1));
        int carChoice = requestAvailableCar(availableCars.size());
        return availableCars.get(carChoice - 1);
    }

    private int requestAvailableCar(int last) {
        int choice = -1;
        while (choice == -1) {
            System.out.println("Выберите номер автомобиля: ");
            choice = LeasingConsoleApp.readUserChoice(scanner);
            if (choice < 1 || choice > last) {
                System.out.println("Неверный ввод, введите номер из списка");
                choice = -1;
            }
        }
        return choice;
    }

    private void setCarStatusToLeased(String vin) {
        cars.stream().filter(car -> car.getVin().equals(vin)).forEach(car -> car.setStatus(CarStatus.LEASED));
    }

    private int requestLeaseTerm() {
        int term = -1;
        while (term == -1) {
            System.out.println("Срок (мес.): ");
            term = LeasingConsoleApp.readUserChoice(scanner);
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

    private void saveCarsToFile() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CARS_FILE_PATH).toFile();
            mapper.writeValue(file, cars);
            System.out.println("Автомобили успешно сохранен в файл!");
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void saveContractToFile(LeasingContract contract) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            String fullPath = Constants.CONTRACTS_DIR_PATH + generateFileName(contract.getId()) + ".json";
            File file = new File(fullPath);
            mapper.writeValue(file, contract);
            System.out.println("Объект сохранён в файл: " + fullPath);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
