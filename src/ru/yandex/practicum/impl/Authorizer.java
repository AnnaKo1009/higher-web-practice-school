package ru.yandex.practicum.impl;

import ru.yandex.practicum.*;

import java.util.Map;
import java.util.Set;

public class Authorizer {
   private final Map<Role, Set<Permission>> permissions;

    public Authorizer (Map<Role, Set<Permission>> permissions) {
        this.permissions = permissions;
    }

    public boolean authorize(User user, PermissionTypes type, ActionContext context) {
        for (Role role : user.getRoles()) {
            Set<Permission> rolePermissions = permissions.get(role);
            if (rolePermissions == null || rolePermissions.isEmpty()) {
                continue;
            }
            for (Permission perm : rolePermissions) {
                if (perm.covers(type) && perm.isAllowed(context)) {
                    return true;
                }
            }
        }
        return false;
    }
}
