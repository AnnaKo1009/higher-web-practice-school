package ru.yandex.practicum.impl;

import ru.yandex.practicum.ActionContext;
import ru.yandex.practicum.Areas;
import ru.yandex.practicum.Condition;
import ru.yandex.practicum.User;

import java.util.Map;
import java.util.Set;

public class StudentScheduleCondition implements Condition {
    private final Map<String, Set<Areas>> studentSchedule;

    public StudentScheduleCondition(Map<String, Set<Areas>> studentSchedule) {
        this.studentSchedule = studentSchedule;
    }

    @Override
    public boolean isSatisfied(ActionContext context) {
        User user = context.getUser();
        Areas area = context.getTargetArea();
        if (user == null || area == null) {
            return false;
        }
        Set<Areas> allowed = studentSchedule.get(user.getLogin());
        return allowed != null && allowed.contains(area);
    }
}
