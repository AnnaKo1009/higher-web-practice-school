package ru.yandex.practicum.impl;

import ru.yandex.practicum.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ActionHandler {
    private final List<User> users;
    private final Set<String> invitations;
    private final Authorizer authorizer;
    private final List<String> actionHistory;
    private final Journal journal;

    public ActionHandler(List<User> users,
                         Set<String> invitations,
                         Authorizer authorizer,
                         List<String> actionHistory,
                         Journal journal) {
        this.users = users;
        this.invitations = invitations;
        this.authorizer = authorizer;
        this.actionHistory = actionHistory;
        this.journal = journal;
    }

    public void handleLeave (User userToLeave) {
        if (userToLeave.getLocation() == null) {
            System.out.println("Пользователь " + userToLeave.getLogin() + " еще не вошел в школу");
            log(userToLeave, "ошибка выхода из локации, пользователь еще не находится в школе");
        } else {
            ActionContext context = new ActionContext(userToLeave, users, userToLeave.getLocation(), invitations);
            PermissionTypes type;
            if (userToLeave.getLocation().equals(Areas.SCHOOL)) {
                type = PermissionTypes.LEAVE_SCHOOL;
            } else {
                type = PermissionTypes.LEAVE;

            }
            if (authorizer.authorize(userToLeave, type, context)) {
                Areas areaToLeave = userToLeave.getLocation();
                userToLeave.leaveArea();
                System.out.println("Пользователь " + userToLeave.getLogin() + " вышел из локации " + areaToLeave);
                log(userToLeave, "выход из локации " + areaToLeave);
            } else {
                System.out.println("Нет доступа на выход");
                log(userToLeave, "ошибка выхода из локации: нет доступа на выход");
            }
        }
    }

    public void handleEnter(User userToEnter, String[] arguments) {
        Areas area = identifyArea(arguments);
        if (area == null) {
            System.out.println("Ошибка входа. Неверная команда");
            log(userToEnter, "ошибка входа в локацию, неверная команда");
            return;
        }
        if (area == Areas.SCHOOL && userToEnter.hasArea(Areas.SCHOOL)) {
            System.out.println("Пользователь " + userToEnter.getLogin() + " уже находится в школе");
           log(userToEnter, "ошибка входа в локацию, пользователь уже находится в локации");
            return;
        } else if (area != Areas.SCHOOL && !userToEnter.hasArea(Areas.SCHOOL)) {
            System.out.println("Пользователь " + userToEnter.getLogin() + " еще не находится в школе. Войдите в школу");
            log(userToEnter, "ошибка входа в локацию, пользователь еще не вошел в школу");
            return;

        } else if (userToEnter.isInArea(area)) {
            System.out.println("Пользователь " + userToEnter.getLogin() + " уже находится в этой локации");
            log(userToEnter, "ошибка входа в локацию, пользователь уже находится в локации");
            return;
        }


        PermissionTypes permissionType =  identifyPermissionType(area);
        ActionContext context = new ActionContext(userToEnter, users, area, invitations);

        if (authorizer.authorize(userToEnter, permissionType, context)) {
            if (area != Areas.SCHOOL) {
                Areas prevArea = userToEnter.getLocation();
                if (prevArea != null && prevArea != Areas.SCHOOL) {
                    userToEnter.leaveArea();
                    log(userToEnter, "выход из локации " + prevArea);
                }
            }
            userToEnter.enterArea(area);
            System.out.println("Пользователь " + userToEnter.getLogin() + " вошел в локацию " + area);
            log(userToEnter, "вход в локацию " + area);
        } else {
            System.out.println("Нет доступа в локацию");
            log(userToEnter, "доступ в локацию " + area + " запрещён");
        }
    }

    public void handleJournal(User user) {
        List<String> allowedLogins = new ArrayList<>();

        for (User student : users) {
            if (!student.hasRole(Roles.STUDENT)) {
                continue;
            }

            ActionContext context = new ActionContext(user,
                    users,
                    user.getLocation(),
                    invitations,
                    student);
            if (authorizer.authorize(user, PermissionTypes.WATCH_JOURNAL, context)) {
                allowedLogins.add(student.getLogin());
            }
        }

        if (allowedLogins.isEmpty()) {
            System.out.println("Нет доступа к журналу");
            log(user, "доступ к журналу оценок запрещён");
        } else {
            printJournal(allowedLogins);
            log(user, "просмотр журнала оценок");
        }
    }

    public void handleGiveMark(User user, String[] arguments) {
        ActionContext context = new ActionContext(user, users, user.getLocation(), invitations);

        if (!authorizer.authorize(user, PermissionTypes.EDIT_JOURNAL, context)) {
            System.out.println("Нет доступа к редактированию журнала");
            log(user, "ошибка редактирования журнала, нет доступа");
            return;
        }

        User student = findUserByLogin(arguments[1]);
        if (student == null) {
            System.out.println("Пользователь с таким логином не найден");
            log(user, "ошибка выставления оценки, ученик с таким логином не найден");
            return;
        }
        if (!student.hasRole(Roles.STUDENT)) {
            System.out.println("Оценки можно ставить только ученикам");
            log(user, "ошибка выставления оценки: " + student.getLogin() + " не является учеником");
            return;
        }

        Integer mark = parseMark(arguments[2]);
        if (mark == null || !journal.addMark(student.getLogin(), mark)) {
            System.out.println("Оценка должна быть числом от 1 до 5");
            log(user, "ошибка выставления оценки: некорректное значение " + arguments[2]);
            return;
        }

        System.out.println("Оценка " + mark + " выставлена ученику " + student.getLogin());
        log(user, "выставил оценку " + mark + " ученику " + student.getLogin());

    }

    public void handleLogout(User user) {
        log(user, "выход из аккаунта");
    }

        private Areas identifyArea(String[] arguments) {
        if (arguments.length > 1 && arguments.length < 4) {
            switch (arguments[1]) {
                case "1":
                    return Areas.SCHOOL;
                case "2":
                    return Areas.CABIN;
                case "3":
                    return Areas.ROOM;
                case "4":
                    if (arguments.length == 3) {
                        switch (arguments[2].toUpperCase()) {
                            case "A":
                                return Areas.CLASS_A;
                            case "B":
                                return Areas.CLASS_B;
                            case "C":
                                return Areas.CLASS_C;
                            case "D":
                                return Areas.CLASS_D;
                        }
                    }
            }
        }
        return null;
    }

    private PermissionTypes identifyPermissionType(Areas area) {
        if (area == null) {
            return null;
        }

        switch(area) {
            case SCHOOL:
                return PermissionTypes.ENTER_SCHOOL;
            case CABIN:
                return PermissionTypes.ENTER_CABIN;
            case ROOM:
                return PermissionTypes.ENTER_ROOM;
            case CLASS_A:
            case CLASS_B:
            case CLASS_C:
            case CLASS_D:
                return PermissionTypes.ENTER_CLASS;
            default:
                return null;
        }
    }

    private void printJournal(List<String> studentLogins) {
       for (String login : studentLogins) {
           List<Integer> marks = journal.getStudentMarks(login);
           if (marks.isEmpty()) {
               System.out.println("Оценок для ученика " + login + " пока нет");
           } else {
               System.out.println("Оценки " + login + ": " + marks);
           }
       }
    }

    private void log(User user, String message) {
        actionHistory.add("Пользователь " + user.getLogin() + " " + user.getIcon() + ": " + message);
    }

    private User findUserByLogin(String login) {
        for (User user : users) {
            if(user.getLogin().equals(login)) {
                return user;
            }
        }
        return null;
    }

    private Integer parseMark(String mark) {
        try {
            return Integer.parseInt(mark.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }


}
