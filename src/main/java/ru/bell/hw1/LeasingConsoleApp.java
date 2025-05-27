package ru.bell.hw1;

import ru.bell.hw1.menus.MainMenu;
import ru.bell.hw1.util.Constants;

import java.util.Scanner;

public class LeasingConsoleApp {

    private final static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new LeasingConsoleApp().run();
    }

    private void run() {
        while (true) {
            MainMenu mainMenu = new MainMenu();
            mainMenu.showMainMenu();
            int choice = readUserChoice();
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

    public static int readUserChoice() {
        String input = scanner.nextLine();
        if (input.matches(Constants.POSITIVE_INT)) return Integer.parseInt(input);
        else {
//            System.out.println("Введите положительное число.");
            return -1;
        }
    }
}
