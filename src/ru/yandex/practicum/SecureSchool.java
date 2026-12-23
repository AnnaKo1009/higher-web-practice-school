package ru.yandex.practicum;

import ru.yandex.practicum.impl.SecureStateImpl;

import java.util.Scanner;

public class SecureSchool {

    private static String currentUser;
    private static final SecureState state = new SecureStateImpl();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        String command = "";
        do {
            showState();
            if (currentUser == null) {
                showLogin();
            } else {
                command = showMenu();
                if (command != null) {
                    state.doAction(currentUser, command.split(" "));
                    if(command.equalsIgnoreCase("Q")){
                        currentUser = null;
                    }
                }
            }
        } while (!"X".equalsIgnoreCase(command));
    }

    private static String showMenu() {
        System.out.println("== [ Menu ] ==");
        System.out.println("E) Enter area:   \n      1) School ");
        System.out.println("     2) Owl Cabin");
        System.out.println("     3) Teachers Room");
        System.out.println("     4) Class A, B, C, or D");
        System.out.println("L) Leave area");
        System.out.println("M) Give mark <student> <mark>");
        System.out.println("J) Watch journal");
        System.out.println("H) Show action history");
        System.out.println("Q) Logout");
        System.out.println();
        System.out.println("X) Exit program");
        String command = scanner.nextLine();
        if (command.isBlank()) {
            command = null;
        }
        if (command != null) {
            String[] commandParts = command.toUpperCase().split(" ");
            switch (commandParts[0]) {
                case "L":
                    if (commandParts.length >= 2) {
                        System.out.println("Too many arguments");
                        command = null;
                    }
                    break;
                case "M":
                    if (commandParts.length != 3) {
                        System.out.println("Wrong number of arguments");
                        command = null;
                    }
                    break;
                case "J":
                case "X":
                    if (commandParts.length > 1) {
                        System.out.println("Too many arguments");
                        command = null;
                    }
                    break;
                case "Q":
                    if (commandParts.length > 1) {
                        System.out.println("Too many arguments");
                        command = null;
                    } else {
                        System.out.println("Выход из аккаунта");
                    }
                    break;
                case "H":
                    showHistory();
                    command = null;
                    break;
                case "E":
                    if(commandParts.length < 2){
                        System.out.println("Too few arguments");
                        command = null;
                    } else {
                        try {
                            int area = Integer.parseInt(commandParts[1]);
                            if (area >= 1 && area <= 3) {
                                if (commandParts.length > 2) {
                                    System.out.println("Too many arguments");
                                    command = null;
                                }
                            } else if (area == 4){
                                if (commandParts.length == 3) {
                                    if(!"ABCD".contains(commandParts[2])){
                                        System.out.println("Invalid arguments");
                                        command = null;
                                    }
                                } else {
                                    System.out.println("Wrong class");
                                    command = null;
                                }
                            } else {
                                System.out.println("Wrong area");
                                command = null;
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid area number");
                            command = null;
                        }
                    }
                    break;
                default:
                    System.out.println("Неизвестная команда, попробуйте снова...");
                    command = null;
            }
        } else {
            System.out.println("Некорректная команда, попробуйте снова...");
        }
        return command;
    }

    private static void showLogin() {
        System.out.println("Введите логин:");
        String login = scanner.nextLine();

        if ("#".equals(login.trim())) {
            showControlMenu();
            return;
        }

        System.out.println("Введите пароль:");
        String password = scanner.nextLine();
        currentUser = state.doAction("login", login, password);
        if (currentUser == null) {
            System.out.println("Неверный логин или пароль");
        }
    }

    private static void showState() {
        StringBuilder stateBuilder = new StringBuilder("--===[ MAGIC SCHOOL ]===--\n");
        for(Object area: state.getAreaList()){
            stateBuilder.append(area).append("\n");
        }
        System.out.println(stateBuilder);
    }

    private static void showHistory() {
        System.out.println("-- [ DAILY HISTORY ] --");
        for(Object action:  state.getActionHistory()){
            System.out.println(action);
        }
    }

    private static void showControlMenu() {
        while (true) {
            System.out.println("** [ Control Menu ] **");
            System.out.println("1) Add Invitation <login>");
            System.out.println("2) Remove Invitation <login>");
            System.out.println("3) Move user <login> <area: school|cabin|room|class_A|class_B|class_C|class_D>");
            System.out.println("4) Clear user locations <login>");
            System.out.println("5) Give mark <login> <mark>");
            System.out.println("6) Exit control menu");

            String command = scanner.nextLine();
            if (!command.isBlank()) {
                String[] commandParts = command.split(" ");
                switch (commandParts[0]) {
                    case "1":
                    case "2":
                    case "4":
                        if (commandParts.length != 2) {
                            System.out.println("Invalid number of arguments");
                            continue;
                        }
                        System.out.println(state.doControl(commandParts));
                        showState();
                        break;
                    case "3":
                    case "5":
                        if (commandParts.length != 3) {
                            System.out.println("Invalid number of arguments");
                            continue;
                        }
                        System.out.println(state.doControl(commandParts));
                        showState();
                        break;
                    case "6":
                        if (commandParts.length != 1) {
                            System.out.println("Invalid number of arguments");
                            break;
                        }
                        return;
                    default:
                        System.out.println("Invalid argument");
                }
            } else {
                System.out.println("The command can't be empty");
            }
        }
    }

}
