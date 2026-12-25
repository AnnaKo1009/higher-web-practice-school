package ru.yandex.practicum.impl;

import ru.yandex.practicum.*;

import java.util.*;

public class SecureStateImpl implements SecureState {

    private final Set<Role> roles = new HashSet<>();
    private final Map<Role, Set<Permission>> permissions = new HashMap<>();
    private final Map<String, String> passwords = new HashMap<>();
    private final List<User> users = new ArrayList<>();
    private final Map<String, String> parentToStudent = new HashMap<>();
    private final Set<String> invitations = new HashSet<>();
    private final List<String> actionHistory = new ArrayList<>();
    private final Map<String, Set<Areas>> studentSchedule = new HashMap<>();

    private final Authorizer authorizer;
    private final Authenticator authenticator;
    private final SchoolControlImpl control;
    private final ActionHandler actionHandler;
    private final Journal journal;
    private final ConditionRules conditionRules;

    public SecureStateImpl() {
        initRoles();
        initFamilyRelations();
        initSchedule();
        conditionRules = new ConditionRules(parentToStudent, studentSchedule);
        initPasswords();
        initUsers();
        initPermissions();

        authorizer = new Authorizer(permissions);
        authenticator = new Authenticator(users, passwords);
        journal = new Journal();
        actionHandler = new ActionHandler(users, invitations, authorizer, actionHistory, journal);
        control = new SchoolControlImpl(invitations, journal, authenticator);
    }

    @Override
    public List<Object> getAreaList() {
        List<Object> result = new ArrayList<>();
        for (Areas area : Areas.values() ){
            List<String> names = new ArrayList<>();
            if (area == Areas.SCHOOL) {
                for (User user : users) {
                    if (user.hasArea(area)) {
                        names.add(user.getLogin() + " " + user.getIcon());
                    }
                }
            } else {
                for (User user : users) {
                    if (user.getLocation() == area) {
                        names.add(user.getLogin() + " " + user.getIcon());
                    }
                }
            }
            result.add(area.name() + ": " + (names.isEmpty() ? "пусто" : String.join(", ", names)));
        }
        return result;
    }

    @Override
    public List<Object> getActionHistory() {
        return List.copyOf(actionHistory);
    }

    @Override
    public String doAction(String action, String... arguments) {

        if (action.equals("login") && arguments != null && arguments.length == 2) {
            User currUser = authenticator.authenticate(arguments[0], arguments[1]);
            if (currUser != null) {
                actionHistory.add("Пользователь " +
                        currUser.getLogin() +
                        " " +
                        currUser.getIcon() +
                        ": вход в аккаунт");
                return currUser.getLogin();
            } else {
                actionHistory.add("Неудачная попытка входа с логином " + arguments[0]);
            }
            return null;
        }

        User user = authenticator.findUser(action);
        if (user == null) return null;

        switch (arguments[0].toUpperCase()) {
            case "L":
                actionHandler.handleLeave(user);
                break;
            case "M":
                actionHandler.handleGiveMark(user, arguments);
                break;
            case "E":
                actionHandler.handleEnter(user, arguments);
                break;
            case "J":
                actionHandler.handleJournal(user);
                break;
            case "Q":
                actionHandler.handleLogout(user);
                break;
        }
    return null;
    }

    @Override
    public String doControl(String[] arguments) {
       String result =  control.handleArguments(arguments);
       actionHistory.add("Управляющее меню: " + result);
       return result;
    }

    private void initRoles() {
        for (Roles roleName : Roles.values()) {
            roles.add(new SchoolRoleImpl(roleName));
        }
    }

    private void initSchedule() {
        studentSchedule.put("roo", Set.of(Areas.CLASS_A, Areas.CLASS_C, Areas.CLASS_D));
    }

    private Role findRole(Roles roleName) {
        for (Role role : roles) {
            if (role.getName() == roleName) {
                return role;
            }
        }
        return null;
    }

    private void initUsers() {
        for (int i = 0; i < SecureDatabase.USERS.length; i++) {
            String login = SecureDatabase.USERS[i];
            String icon = SecureDatabase.USER_ICONS.get(login);
            Roles roleName = Roles.valueOf(SecureDatabase.USER_ROLES[i][0]);
            Role role = findRole(roleName);

            users.add(new User(login, icon, role));
        }
    }

    private void initFamilyRelations() {
       parentToStudent.put("kanga", "roo");
    }

    private void initPasswords() {
        for (int i = 0; i < SecureDatabase.USERS.length; i++) {
            passwords.put(SecureDatabase.USERS[i], SecureDatabase.PASSWORDS[i]);
        }
    }

    private void initPermissions() {
        for (int i = 0; i < SecureDatabase.ROLE_ACTIONS.length; i++) {
            Role role = findRole(Roles.valueOf(SecureDatabase.ROLE_ACTIONS[i][0]));
            Set<Permission> permissionSet = new HashSet<>();
            for (int k = 1; k < SecureDatabase.ROLE_ACTIONS[i].length; k++) {
                String string = SecureDatabase.ROLE_ACTIONS[i][k].toUpperCase();
                boolean isConditionInStr = string.contains("?");

                String permissionString = string.replace(':', '_');
                String permissionResultString = permissionString.replace("?", "");
                PermissionTypes type = PermissionTypes.valueOf(permissionResultString);

                List<Condition> conditions = conditionRules.getConditions(role.getName(), type);
                if (isConditionInStr && conditions.isEmpty()) {
                    throw new IllegalStateException(
                            "Право " + type + " для роли " + role.getName()
                                    + " помечено как условное (?), но условия не зарегистрированы в ConditionRules");
                }

                if (!isConditionInStr && !conditions.isEmpty()) {
                    throw new IllegalStateException(
                            "Право " + type + " для роли " + role.getName()
                                    + " безусловное (нет ?), но в ConditionRules для него зарегистрированы условия");
                }

                SchoolPermissionImpl newPermission = new SchoolPermissionImpl(type, conditions);
                permissionSet.add(newPermission);
            }
            permissions.put(role, permissionSet);
        }
    }
}

