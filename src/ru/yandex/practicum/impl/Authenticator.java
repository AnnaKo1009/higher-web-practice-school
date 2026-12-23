package ru.yandex.practicum.impl;

import ru.yandex.practicum.User;

import java.util.List;
import java.util.Map;

public class Authenticator {
    private final List<User> users;
    private final Map<String, String> passwords;

    public Authenticator(List<User> users, Map<String, String> passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    public User authenticate(String login, String password) {
        User checkUser = findUser(login);
        if (checkUser != null) {
            String userPassword = passwords.get(checkUser.getLogin());
            if (password.equals(userPassword)) {
                return checkUser;
            }
        }
        return null;
    }

    public User findUser(String login) {
        for (User user : users) {
            if (login.equals(user.getLogin())) {
                return user;
            }
        }
        return null;
    }
}
