package ru.yandex.practicum.impl;

import ru.yandex.practicum.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConditionRules {
    private final Map<Roles, Map<PermissionTypes, List<Condition>>> rules = new EnumMap<>(Roles.class);

    public ConditionRules(Map<String, String> parentToStudent, Map<String, Set<Areas>> studentSchedule) {
        register(Roles.TEACHER, PermissionTypes.ENTER_CABIN,
                new DirectorInCabinCondition(), new InvitationToCabinCondition());
        register(Roles.STUDENT, PermissionTypes.ENTER_CLASS,
                new TeacherInSameAreaCondition(), new StudentScheduleCondition(studentSchedule));
        register(Roles.PARENT, PermissionTypes.ENTER_CABIN,
                new DirectorInCabinCondition(), new InvitationToCabinCondition());
        register(Roles.STUDENT, PermissionTypes.WATCH_JOURNAL,
                new TeacherInSameAreaCondition());
        register(Roles.PARENT, PermissionTypes.WATCH_JOURNAL,
                new TeacherInSameAreaCondition(), new OwnChildCondition(parentToStudent));
    }

    public void register(Roles role, PermissionTypes type, Condition... conditions) {
        rules.computeIfAbsent(role, r -> new EnumMap<>(PermissionTypes.class)).put(type, List.of(conditions));
    }

    public List<Condition> getConditions(Roles role, PermissionTypes type) {
        Map<PermissionTypes, List<Condition>> byType = rules.get(role);
        if(byType == null) {
            return List.of();
        }
        return byType.getOrDefault(type, List.of());
    }
}
