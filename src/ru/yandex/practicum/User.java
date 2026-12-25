package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class User {
    private final String login;
    private final String icon;
    private final Set<Role> userRoles;
    private final List<Areas> locations;

    public User (String login, String icon, Role role) {
        this.login = login;
        this.icon = icon;

        userRoles = new HashSet<>();
        userRoles.add(role);
        locations = new ArrayList<>();
    }

    public String getLogin() {
        return login;
    }

    public String getIcon() {
        return icon;
    }

    public Set<Role> getRoles() {
        return Set.copyOf(userRoles);
    }

    public Areas getLocation() {
        if (locations.isEmpty()) {
            return null;
        } else {
        return locations.get(locations.size() - 1);
        }
    }

    public void enterArea(Areas area) {
        locations.add(area);
    }

    public boolean leaveArea() {
        if (locations.isEmpty()) {
            return false;
        } else {
            locations.remove(locations.size() - 1);
            return true;
        }
    }

    public boolean isInArea(Areas area) {
        if (locations.isEmpty()) {
            return false;
        } else {
            return getLocation() == area;
        }

    }

    public boolean hasArea(Areas area) {
        return locations.contains(area);
    }

    public boolean hasRole(Roles roleName) {
        for (Role role : userRoles) {
            if (role.getName() == roleName) {
                return true;
            }
        }
        return false;
    }

    public void clearAllLocations() {
        locations.clear();
    }
}
