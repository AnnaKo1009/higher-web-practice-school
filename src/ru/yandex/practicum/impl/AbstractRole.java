package ru.yandex.practicum.impl;

import ru.yandex.practicum.Role;
import ru.yandex.practicum.Roles;

import java.util.Objects;

public abstract class AbstractRole implements Role {
    private final Roles name;

    protected AbstractRole(Roles name) {
        this.name = name;
    }

    @Override
    public Roles getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AbstractRole that = (AbstractRole) o;
        return name == that.name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

}
