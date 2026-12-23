package ru.yandex.practicum.impl;

import ru.yandex.practicum.*;

public class TeacherInSameAreaCondition implements Condition {

    @Override
    public boolean isSatisfied(ActionContext context) {
            for (User user : context.getAllUsers()) {
                if (user.hasRole(Roles.TEACHER) && user.isInArea(context.getTargetArea())) {
                    return true;
                }
            }
        return false;
    }
}
