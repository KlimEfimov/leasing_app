package ru.bell;

import ru.bell.menus.MainMenu;
import ru.bell.util.Constants;

import java.util.Scanner;

public class LeasingConsoleApp {

    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new LeasingConsoleApp().run();
    }

    private void run() {
        while (true) {
            MainMenu mainMenu = new MainMenu(scanner);
            mainMenu.showMainMenu();
            int choice = readUserChoice(scanner);
            mainMenu.processMainMenu(choice);
        }
    }

//    public static int readUserChoice(Scanner scanner) {
//        String input = scanner.nextLine();
//        if (input.matches("\\d+")) return Integer.parseInt(input);
//        else {
//            System.out.println("Введите положительное число.");
//            return -1;
//        }
//    }

    public static int readUserChoice(Scanner scanner) {
        String input = scanner.nextLine();
        if (input.matches(Constants.POSITIVE_INT)) return Integer.parseInt(input);
        else {
//            System.out.println("Введите положительное число.");
            return -1;
        }
    }
}
