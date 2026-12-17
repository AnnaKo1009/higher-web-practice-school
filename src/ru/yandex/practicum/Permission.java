package ru.yandex.practicum;

public interface Permission {

    public PermissionTypes getPermissionType();

    public boolean isAllowed(ActionContext context);

}
