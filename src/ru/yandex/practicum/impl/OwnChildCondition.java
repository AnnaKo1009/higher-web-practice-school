package ru.yandex.practicum.impl;

import ru.yandex.practicum.ActionContext;
import ru.yandex.practicum.Condition;
import ru.yandex.practicum.User;

import java.util.Map;

public class OwnChildCondition implements Condition {
    private final Map<String, String> parentToStudent;

    public OwnChildCondition(Map<String, String> parentToStudent) {
        this.parentToStudent = parentToStudent;
    }

    @Override
    public boolean isSatisfied(ActionContext context) {
        User targetUser = context.getTargetUser();
        User user = context.getUser();

        if (targetUser == null || user == null) {
            return false;
        }

        String childLogin = parentToStudent.get(user.getLogin());
        return childLogin != null && childLogin.equals(targetUser.getLogin());
    }
}
