package ru.yandex.practicum.impl;

import ru.yandex.practicum.Role;
import ru.yandex.practicum.Roles;

public abstract class AbstractRole implements Role {
    protected Roles name;

    protected AbstractRole(Roles name) {
        this.name = name;
    }

    @Override
    public Roles getName() {
        return name;
    }

}
