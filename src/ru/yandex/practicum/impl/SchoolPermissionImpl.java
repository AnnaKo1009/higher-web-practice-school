package ru.yandex.practicum.impl;

import ru.yandex.practicum.Condition;
import ru.yandex.practicum.PermissionTypes;

import java.util.List;

public class SchoolPermissionImpl extends AbstractPermission {

    public SchoolPermissionImpl(PermissionTypes type, List<Condition> conditions) {
        super(type, conditions);
    }
}
