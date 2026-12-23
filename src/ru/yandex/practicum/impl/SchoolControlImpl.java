package ru.yandex.practicum.impl;

import ru.yandex.practicum.Areas;
import ru.yandex.practicum.Journal;
import ru.yandex.practicum.Roles;
import ru.yandex.practicum.User;

import java.util.Set;

public class SchoolControlImpl {
    private final Set<String> invitations;
    private final Journal journal;
    private final Authenticator authenticator;



    public SchoolControlImpl(Set<String> invitations,
                             Journal journal,
                             Authenticator authenticator) {
        this.invitations = invitations;
        this.journal = journal;
        this.authenticator = authenticator;

    }

    public String handleArguments(String[] arguments) {
        switch(arguments[0]) {
            case "1":
                return addInvitation(arguments[1]);
            case "2":
                return removeInvitation(arguments[1]);
            case "3":
                return moveUser(arguments[1], arguments[2]);
            case "4":
                return clearLocations(arguments[1]);
            case "5":
                return giveMark(arguments[1], arguments[2]);

            default:
                return "Неизвестная команда";

        }
    }

    private String addInvitation(String login) {
        User userToAdd = authenticator.findUser(login);
               if (userToAdd == null) {
                   return "Ошибка добавления: пользователь с таким login не найден";
               } else if (invitations.contains(userToAdd.getLogin())) {
                   return "Ошибка добавления: пользователь с таким login уже есть в списке приглашений";
               } else {
                   invitations.add(userToAdd.getLogin());
                   return "Приглашение для пользователя "
                           + userToAdd.getLogin()
                           + " "
                           + userToAdd.getIcon()
                           + " добавлено";
               }
    }

    private String removeInvitation(String login) {
        if (invitations.contains(login)) {
            User userToRemove = authenticator.findUser(login);
            invitations.remove(login);
            return "Приглашение для пользователя "
                    + userToRemove.getLogin()
                    + " "
                    + userToRemove.getIcon()
                    + " удалено";
        } else {
            return "Ошибка удаления: пользователь с таким login не найден в списке приглашений";
        }
    }

    private String moveUser(String login, String areaStr) {
        User userToMove = authenticator.findUser(login);
        Areas area = findArea(areaStr);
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
                    + " "
                    + userToMove.getIcon()
                    + " перемещен в локацию "
                    + area;
        }
    }

    private String clearLocations(String login) {
        User userToClearLocations = authenticator.findUser(login);
                if (userToClearLocations == null) {
                    return "Ошибка очистки списка локаций: пользователь с таким логином не найден";
                } else {
                    userToClearLocations.clearAllLocations();
                    return "Локации пользователя "
                            + userToClearLocations.getLogin()
                            + " "
                            + userToClearLocations.getIcon()
                            + " очищены";
                }
    }

    private String giveMark(String login, String markStr) {
        User userToGiveMark = authenticator.findUser(login);
        if (userToGiveMark == null) {
            return "Ошибка выставления оценки: пользователь с таким login не найден";
        }
        if (!userToGiveMark.hasRole(Roles.STUDENT)) {
            return "Ошибка выставления оценки: пользователь не является учеником";
        }
        Integer mark = getMarkFromStr(markStr);
            if (mark == null || !journal.addMark(userToGiveMark.getLogin(), mark)) {
                return "Ошибка выставления оценки: введенное значение некорректно, только цифры от 1 до 5";
            }

        return "Оценка добавлена в журнал для ученика "
                + userToGiveMark.getLogin()
                + " "
                + userToGiveMark.getIcon();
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
