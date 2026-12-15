package ru.yandex.practicum;

import java.util.ArrayList;
import java.util.List;

public class User {
    private final String login;
    private final String password;
    private final Role role;
    private final List<String> locations;

    public User (String login, String password, Role role) {
        this.login = login;
        this.password = password;
        this.role = role;
        locations = new ArrayList<>();
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public String getLocation() {
        if (locations.isEmpty()) {
            return null;
        } else {
        return locations.get(locations.size() - 1);
        }
    }

    public void enterArea(String area) {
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

    public boolean isInArea(String area) {
        return locations.contains(area);
    }
}
