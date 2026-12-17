package ru.yandex.practicum.impl;

import ru.yandex.practicum.Areas;
import ru.yandex.practicum.Roles;
import ru.yandex.practicum.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SchoolControlImpl {
    private final List<User> users;
    private final Set<String> invitations;
    private final Map<String, List<Integer>> journal;



    public SchoolControlImpl(List<User> users, Set<String> invitations, Map<String, List<Integer>> journal) {
        this.users = users;
        this.invitations = invitations;
        this.journal = journal;
    }

    public String handleArguments(String[] arguments) {
        switch(arguments[0]) {
            case "1":
               User userToAdd = findUser(arguments[1]);
               if (userToAdd == null) {
                   return "Ошибка добавления: пользователь с таким login не найден";
               } else if (invitations.contains(userToAdd.getLogin())) {
                   return "Ошибка добавления: пользователь с таким login уже есть в списке приглашений";
               } else {
                   invitations.add(userToAdd.getLogin());
                   return "Приглашение для пользователя "
                           + userToAdd.getLogin()
                           + userToAdd.getIcon()
                           + " добавлено";
               }
            case "2":
                    if (invitations.contains(arguments[1])) {
                        User userToRemove = findUser(arguments[1]);
                        invitations.remove(arguments[1]);
                        return "Приглашение для пользователя "
                                + userToRemove.getLogin()
                                + userToRemove.getIcon()
                                + " удалено";
                    } else {
                        return "Ошибка удаления: пользователь с таким login не найден в списке приглашений";
                    }
            case "3":
                User userToMove = findUser(arguments[1]);
                Areas area = findArea(arguments[2]);
                if (userToMove == null) {
                    return "Ошибка перемещения: пользователь с таким login не найден";
                } else if (area == null) {
                    return "Ошибка перемещения: такая локация не существует";
                } else {
                    userToMove.clearAllLocations();
                    if (area == Areas.SCHOOL) {
                        userToMove.enterArea(area);
                    } else {
                        userToMove.enterArea(Areas.SCHOOL);
                        userToMove.enterArea(area);
                    }
                    return "Пользователь "
                            + userToMove.getLogin()
                            + userToMove.getIcon()
                            + " перемещен в локацию "
                            + area;
                }
            case "4":
                User userToClearLocations = findUser(arguments[1]);
                if (userToClearLocations == null) {
                    return "Ошибка очистки списка локаций: пользователь с таким логином не найден";
                } else {
                    userToClearLocations.clearAllLocations();
                    return "Локации пользователя "
                            + userToClearLocations.getLogin()
                            + userToClearLocations.getIcon()
                            + " очищены";
                }
            case "5":
                User userToGiveMark = findUser(arguments[1]);
                if (userToGiveMark == null) {
                    return "Ошибка выставления оценки: пользователь с таким login не найден";
                } else if (userToGiveMark.hasRole(Roles.STUDENT)) {
                    Integer mark = getMarkFromStr(arguments[2]);
                    if (mark != null && (mark > 0 && mark < 6)) {
                        List<Integer> marks = journal.computeIfAbsent(userToGiveMark.getLogin(), k -> new ArrayList<>());
                        marks.add(mark);
                        return "Оценка добавлена в журнал для ученика "
                                + userToGiveMark.getLogin()
                                + userToGiveMark.getIcon();
                    } else {
                        return "Ошибка выставления оценки: введенное значение некорректно, только цифры от 1 до 5";
                    }
                } else {
                    return "Ошибка выставления оценки: пользователь не является учеником";
                }
            default:
                return "Неизвестная команда";

        }
    }


    public User findUser(String login) {
        for (User user: users) {
            if (user.getLogin().equals(login)) {
                return user;
            }
        }
        return null;
    }

    public Areas findArea(String area) {
       for (Areas a : Areas.values()) {
           if (a.name().equals(area.toUpperCase())) {
               return a;
           }
       }
       return null;
    }

    public Integer getMarkFromStr(String str) {
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e){
            return null;
        }
    }

}
