package ru.yandex.practicum.impl;

import ru.yandex.practicum.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SecureStateImpl implements SecureState {

    private final Map<Roles, Role> roles = new HashMap<>();
    private final Map<String, User> users = new HashMap<>();

    public SecureStateImpl() {
        initRoles();
        initUsers();
    }

    @Override
    public List<Object> getAreaList() {
        return List.of();
    }

    @Override
    public List<Object> getActionHistory() {
        return List.of();
    }

    @Override
    public String doAction(String action, String... arguments) {
        throw new RuntimeException("Not implemented");
    }

    private void initRoles() {
        for (Roles roleName : Roles.values()) {
            roles.put(roleName, new SchoolRoleImpl(roleName));
        }
    }

    private void initUsers() {
        for (int i = 0; i < SecureDatabase.USERS.length; i++) {
            User newUser = new User(SecureDatabase.USERS[i],
                    SecureDatabase.PASSWORDS[i],
                   roles.get(Roles.valueOf(SecureDatabase.USER_ROLES[i][0])));
            users.put(SecureDatabase.USERS[i], newUser);
        }
    }
}


