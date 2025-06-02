package ru.bell.hw3;

import ru.bell.hw3.util.Constants;
import ru.bell.hw3.util.DBInitializer;

import java.util.Scanner;

public class LeasingConsoleApp {
    private final static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new LeasingConsoleApp().run();
    }

    private void run() {
        DBInitializer initializer = new DBInitializer();
        initializer.initializeDBAsync()
                .thenRun(() -> System.out.println("База данных готова к работе."))
                .exceptionally(ex -> {
                    System.err.println("Failed to initialize DB: " + ex.getMessage());
                    return null;
                });
        while (true) {
            ru.bell.hw3.menus.MainMenu mainMenu = new ru.bell.hw3.menus.MainMenu();
            mainMenu.showMainMenu();
            int choice = readUserChoice();
            mainMenu.processMainMenu(choice);
        }
    }

    public static int readUserChoice() {
        String input = scanner.nextLine();
        if (input.matches(Constants.POSITIVE_INT)) return Integer.parseInt(input);
        else {
            System.out.println("Введите положительное число.");
            return -1;
        }
    }
}