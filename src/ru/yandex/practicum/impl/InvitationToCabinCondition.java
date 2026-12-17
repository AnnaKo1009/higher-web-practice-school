package ru.yandex.practicum.impl;

import ru.yandex.practicum.ActionContext;
import ru.yandex.practicum.Condition;

public class InvitationToCabinCondition implements Condition {

    @Override
    public boolean isSatisfied(ActionContext context) {
        for (String userLogin : context.getInvitations()) {
            if (context.getUser().getLogin().equals(userLogin)) {
                return true;
            }
        }
        return false;
    }
}
