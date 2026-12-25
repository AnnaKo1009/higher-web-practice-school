package ru.yandex.practicum.impl;

import ru.yandex.practicum.*;

public class DirectorInCabinCondition implements Condition {

    @Override
    public boolean isSatisfied(ActionContext context) {
        for (User user : context.getAllUsers()) {
            if (user.hasRole(Roles.CHIEF) && user.isInArea(Areas.CABIN)) {
                return true;
            }
        }
        return false;
    }
}
