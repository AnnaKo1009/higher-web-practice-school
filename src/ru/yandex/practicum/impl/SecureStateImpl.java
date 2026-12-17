package ru.yandex.practicum.impl;

import ru.yandex.practicum.*;

import java.util.*;

public class SecureStateImpl implements SecureState {

    private final Set<Role> roles = new HashSet<>();
    private final List<User> users = new ArrayList<>();
    private final Map<String, String> passwords = new HashMap<>();
    private final Map<Role, Set<Permission>> permissions = new HashMap<>();
    private final Set<String> invitations = new HashSet<>();
    private final List<String> actionHistory = new ArrayList<>();
    private final Map<String, List<Integer>> journal = new HashMap<>();

    private final SchoolControlImpl control = new SchoolControlImpl(users, invitations, journal);

    public SecureStateImpl() {
        initRoles();
        initPermissions();
        initPasswords();
        initUsers();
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
            User currUser = authenticate(arguments[0], arguments[1]);
            if (currUser != null) {
                actionHistory.add("Пользователь " +
                        currUser.getLogin() +
                        currUser.getIcon() +
                        ": вход в аккаунт");
                return currUser.getLogin();
            }
            return null;
        }
        if (arguments[0].equals("L")) {
            User userToLeave = findUser(action);
            if (userToLeave.getLocation() == null) {
                System.out.println("Пользователь " + userToLeave.getLogin() + " еще не вошел в школу");
                actionHistory.add("Пользователь "
                        + userToLeave.getLogin()
                        + userToLeave.getIcon()
                        + ": ошибка выхода из локации, пользователь еще не находится в школе");
            } else {
                ActionContext context = new ActionContext(userToLeave, users, userToLeave.getLocation(), invitations);
                PermissionTypes type;
                if (userToLeave.getLocation().equals(Areas.SCHOOL)) {
                    type = PermissionTypes.LEAVE_SCHOOL;
                } else {
                    type = PermissionTypes.LEAVE;

                }
                if (authorize(userToLeave, type, context)) {
                    userToLeave.leaveArea();
                    System.out.println("Пользователь " + userToLeave.getLogin() + " вышел из локации");
                    actionHistory.add("Пользователь "
                            + userToLeave.getLogin()
                            + userToLeave.getIcon()
                            + ": выход из локации");
                }
            }
        }
            if (arguments[0].equals("E")) {
                User userToEnter = findUser(action);
                Areas area = identifyArea(arguments);
                if (area == null) {
                    System.out.println("Ошибка входа. Неверная команда");
                    actionHistory.add("Пользователь "
                            + userToEnter.getLogin()
                            + userToEnter.getIcon()
                            + ": ошибка входа в локацию, неверная команда");
                    return null;
                }
                if (area == Areas.SCHOOL && userToEnter.hasArea(Areas.SCHOOL)) {
                    System.out.println("Пользователь " + userToEnter.getLogin() + " уже находится в школе");
                    actionHistory.add("Пользователь "
                            + userToEnter.getLogin()
                            + userToEnter.getIcon()
                            + ": ошибка входа в локацию, пользователь уже находится в локации");
                    return null;
                } else if (userToEnter.isInArea(area)) {
                    System.out.println("Пользователь " + userToEnter.getLogin() + " уже находится в этой локации");
                    actionHistory.add("Пользователь "
                            + userToEnter.getLogin()
                            + userToEnter.getIcon()
                            + ": ошибка входа в локацию, пользователь уже находится в локации");
                    return null;
                }

                PermissionTypes permissionType =  identifyPermissionType(area);
                ActionContext context = new ActionContext(userToEnter, users, area, invitations);

               if (authorize(userToEnter, permissionType, context)) {
                   userToEnter.enterArea(area);
                   System.out.println("Пользователь " + userToEnter.getLogin() + " вошел в локацию " + area);
                   actionHistory.add("Пользователь "
                           + userToEnter.getLogin()
                           + userToEnter.getIcon()
                           + ": вход в локацию " + area);
               } else {
                   System.out.println("Нет доступа в локацию");
                   actionHistory.add("Пользователь "
                           + userToEnter.getLogin()
                           + userToEnter.getIcon()
                           + ": доступ в локацию " + area + " запрещён");
               }
            }
        return null;

    }

    @Override
    public String doControl(String[] arguments) {
       return control.handleArguments(arguments);
    }

    private void initRoles() {
        for (Roles roleName : Roles.values()) {
            roles.add(new SchoolRoleImpl(roleName));
        }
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
                String permissionString = string.replace(':', '_');
                String permissionResultString = permissionString.replace("?", "");
                PermissionTypes type = PermissionTypes.valueOf(permissionResultString);

                List<Condition> conditions = new ArrayList<>();
                addConditions(role, type, conditions);

                SchoolPermissionImpl newPermission = new SchoolPermissionImpl(type, conditions);
                permissionSet.add(newPermission);
            }
            permissions.put(role, permissionSet);
        }
    }

    private User authenticate(String login, String password) {
        User checkUser = findUser(login);
        if (checkUser != null) {
            String userPassword = passwords.get(checkUser.getLogin());
            if (password.equals(userPassword)) {
                return checkUser;
            }
        }
        return null;
    }

    private User findUser(String login) {
        for (User user : users) {
            if (login.equals(user.getLogin())) {
                return user;
            }
        }
        return null;
    }

    private boolean authorize(User user, PermissionTypes type, ActionContext context) {
        for (Role role : user.getRoles()) {
            Set<Permission> rolePermissions = permissions.get(role);
            if (rolePermissions == null || rolePermissions.isEmpty()) {
                continue;
            }
            for (Permission perm : rolePermissions) {
                if (isTypeSuitable(perm.getPermissionType(), type)) {
                    if (perm.isAllowed(context)) return true;
                }
            }
        }
        return false;
    }

    private boolean isTypeSuitable(PermissionTypes userPermission, PermissionTypes requiredPermission) {
        if (userPermission == requiredPermission ||
                requiredPermission.name().startsWith(userPermission.name() + "_")) {
            return true;
        }
        return false;
    }

    private Areas identifyArea(String[] arguments) {
        if (arguments.length > 1 && arguments.length < 4) {
            switch (arguments[1]) {
                case "1":
                    return Areas.SCHOOL;
                case "2":
                    return Areas.CABIN;
                case "3":
                    return Areas.ROOM;
                case "4":
                    if (arguments.length == 3) {
                        switch (arguments[2]) {
                            case "A":
                                return Areas.CLASS_A;
                            case "B":
                                return Areas.CLASS_B;
                            case "C":
                                return Areas.CLASS_C;
                            case "D":
                                return Areas.CLASS_D;
                        }
                    }
            }
        }
        return null;
    }

    private PermissionTypes identifyPermissionType(Areas area) {
        if (area == null) {
            return null;
        }

        switch(area) {
            case SCHOOL:
                return PermissionTypes.ENTER_SCHOOL;
            case CABIN:
                return PermissionTypes.ENTER_CABIN;
            case ROOM:
                return PermissionTypes.ENTER_ROOM;
            case CLASS_A:
            case CLASS_B:
            case CLASS_C:
            case CLASS_D:
                return PermissionTypes.ENTER_CLASS;
            default:
                return null;
        }
    }

    private void addConditions(Role role, PermissionTypes type, List<Condition> conditions) {
        if (role.getName() == Roles.TEACHER && type == PermissionTypes.ENTER_CABIN) {
            conditions.add(new DirectorInCabinCondition());
            conditions.add(new InvitationToCabinCondition());
        } else if (role.getName() == Roles.STUDENT && type == PermissionTypes.ENTER_CLASS) {
            conditions.add(new TeacherInClassCondition());
        } else if (role.getName() == Roles.PARENT && type == PermissionTypes.ENTER_CABIN) {
            conditions.add(new DirectorInCabinCondition());
            conditions.add(new InvitationToCabinCondition());
        }
    }

}

