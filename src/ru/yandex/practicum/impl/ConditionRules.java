package ru.yandex.practicum.impl;

import ru.yandex.practicum.Condition;
import ru.yandex.practicum.PermissionTypes;
import ru.yandex.practicum.Roles;

import java.util.List;
import java.util.Map;

public class ConditionRules {

    public static List<Condition> getConditions(Roles role, PermissionTypes type, Map<String, String> parentToStudent) {
        if (role == Roles.TEACHER && type == PermissionTypes.ENTER_CABIN) {
            return List.of(new DirectorInCabinCondition(), new InvitationToCabinCondition());
        } else if (role == Roles.STUDENT && type == PermissionTypes.ENTER_CLASS) {
            return List.of(new TeacherInSameAreaCondition());
        } else if (role == Roles.PARENT && type == PermissionTypes.ENTER_CABIN) {
            return List.of(new DirectorInCabinCondition(), new InvitationToCabinCondition());
        } else if (role == Roles.STUDENT && type == PermissionTypes.WATCH_JOURNAL) {
           return List.of(new TeacherInSameAreaCondition());
        } else if (role == Roles.PARENT && type == PermissionTypes.WATCH_JOURNAL) {
            return List.of(new TeacherInSameAreaCondition(), new OwnChildCondition(parentToStudent));
        }
        return List.of();
    }
}
