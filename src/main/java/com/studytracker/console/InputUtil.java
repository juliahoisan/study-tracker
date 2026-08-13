package com.studytracker.console;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputUtil {
    private final Scanner scanner;

    public InputUtil(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("You need to write an integer. Please try again.");
            }
        }
    }

    public LocalDate readDate(String prompt, LocalDate defaultValue) {
        while (true) {
            System.out.print(prompt + " (date format yyyy-mm-dd, Enter = today): ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return defaultValue;
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Incorrect date format. Please try again.");
            }
        }
    }

    public boolean confirm(String prompt) {
        System.out.print(prompt + " (y/n): ");
        String line = scanner.nextLine().trim().toLowerCase();
        return line.equals("y") || line.equals("yes");
    }
}