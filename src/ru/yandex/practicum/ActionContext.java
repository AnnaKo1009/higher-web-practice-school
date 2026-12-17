package ru.yandex.practicum;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ActionContext {
    private final User user;
    private final List<User> allUsers;
    private final Areas targetArea;
    private final Set<String> invitations;

    public ActionContext(User user, List<User> allUsers, Areas targetArea, Set<String> invitations) {
        this.user = user;
        this.allUsers = allUsers;
        this.targetArea = targetArea;
        this.invitations = invitations;
    }

    public User getUser() {
        return user;
    }

    public Areas getTargetArea() {
        return targetArea;
    }

    public List<User> getAllUsers() {
        return allUsers;
    }

    public Set<String> getInvitations() {
        return invitations;
    }

}
