package ru.yandex.practicum;

import java.util.List;
import java.util.Set;

public class ActionContext {
    private final User user;
    private final List<User> allUsers;
    private final Areas targetArea;
    private final Set<String> invitations;
    private final User targetUser;

    public ActionContext(User user, List<User> allUsers, Areas targetArea, Set<String> invitations) {
        this(user, allUsers, targetArea, invitations, null);
    }

    public ActionContext(User user, List<User> allUsers, Areas targetArea, Set<String> invitations, User targetUser) {
        this.user = user;
        this.allUsers = allUsers;
        this.targetArea = targetArea;
        this.invitations = invitations;
        this.targetUser = targetUser;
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

    public User getTargetUser() {
        return targetUser;
    }

}
