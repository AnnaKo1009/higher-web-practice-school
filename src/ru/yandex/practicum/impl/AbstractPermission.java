package ru.yandex.practicum.impl;

import ru.yandex.practicum.ActionContext;
import ru.yandex.practicum.Condition;
import ru.yandex.practicum.Permission;
import ru.yandex.practicum.PermissionTypes;

import java.util.List;

public abstract class AbstractPermission implements Permission {
    private final PermissionTypes type;
    private final List<Condition> conditions;

    protected AbstractPermission(PermissionTypes type, List<Condition> conditions) {
        this.type = type;
        this.conditions = conditions;
    }

    @Override
    public PermissionTypes getPermissionType() {
        return type;
    }

    @Override
    public boolean isAllowed(ActionContext context) {
        if (conditions.isEmpty()) {
            return true;
        } else {
            for (Condition cond : conditions) {
                if (!cond.isSatisfied(context)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean covers(PermissionTypes required) {
        if (required == null) {
            return false;
        }
        if (type == required) {
            return true;
        }
         return required.name().startsWith(type.name() + "_");

    }

}
