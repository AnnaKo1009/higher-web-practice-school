package ru.yandex.practicum;

public interface Permission {

    PermissionTypes getPermissionType();

    boolean isAllowed(ActionContext context);

    boolean covers(PermissionTypes required);

}
