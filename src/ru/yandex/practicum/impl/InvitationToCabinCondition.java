package ru.yandex.practicum.impl;

import ru.yandex.practicum.ActionContext;
import ru.yandex.practicum.Condition;

public class InvitationToCabinCondition implements Condition {

    @Override
    public boolean isSatisfied(ActionContext context) {
        return context.getInvitations() != null
                && context.getUser() != null
                && context.getInvitations().contains(context.getUser().getLogin());
    }
}
