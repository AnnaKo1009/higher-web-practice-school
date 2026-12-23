package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.impl.Authorizer;
import ru.yandex.practicum.impl.SchoolPermissionImpl;
import ru.yandex.practicum.impl.SchoolRoleImpl;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthorizerTest {

    @Test
    public void generalPermissionCoversSpecificTypes() {
        Permission permission = new SchoolPermissionImpl(PermissionTypes.ENTER, List.of());

        assertTrue(permission.covers(PermissionTypes.ENTER_CABIN));
        assertTrue(permission.covers(PermissionTypes.ENTER_SCHOOL));
        assertTrue(permission.covers(PermissionTypes.ENTER_CLASS));
        assertFalse(permission.covers(PermissionTypes.LEAVE));
    }

    @Test
    public void specificPermissionDoesNotCoverGeneralOrOtherSpecific() {
        Permission permission = new SchoolPermissionImpl(PermissionTypes.ENTER_SCHOOL, List.of());

        assertTrue(permission.covers(PermissionTypes.ENTER_SCHOOL));
        assertFalse(permission.covers(PermissionTypes.ENTER));
        assertFalse(permission.covers(PermissionTypes.ENTER_CABIN));
    }

    @Test
    public void permissionWithoutConditionsIsAllowed() {
        Permission permission = new SchoolPermissionImpl(PermissionTypes.ENTER_ROOM, List.of());

        User user = new User("piglet","🐷", new SchoolRoleImpl(Roles.TEACHER));
        ActionContext context = new ActionContext(user, List.of(user), Areas.ROOM, Set.of());

        assertTrue(permission.isAllowed(context));
    }

    @Test
    public void allConditionsMustBeSatisfied() {
        Condition alwaysTrue = context -> true;
        Condition alwaysFalse = context -> false;
        Permission permission = new SchoolPermissionImpl(PermissionTypes.ENTER_CABIN, List.of(alwaysTrue, alwaysFalse));
        User user = new User("piglet","🐷", new SchoolRoleImpl(Roles.TEACHER));
        ActionContext cont = new ActionContext(user, List.of(user), Areas.CABIN, Set.of());

        assertFalse(permission.isAllowed(cont));
    }

    @Test
    public void authorizeAllowsSpecificTypeUsingGeneralPermission() {
        Role role = new SchoolRoleImpl(Roles.CHIEF);
        Permission enterAny = new SchoolPermissionImpl(PermissionTypes.ENTER, List.of());
        Authorizer authorizer = new Authorizer(Map.of(role, Set.of(enterAny)));

        User user = new User("owl","🦉", role);
        ActionContext context = new ActionContext(user, List.of(user), Areas.CABIN, Set.of());

        assertTrue(authorizer.authorize(user, PermissionTypes.ENTER_CABIN, context));
    }

    @Test
    public void authorizeForbidsWhenRoleHasNoPermission() {
        Role role = new SchoolRoleImpl(Roles.GUARD);
        Permission enterSchool = new SchoolPermissionImpl(PermissionTypes.ENTER_SCHOOL, List.of());
        Authorizer authorizer = new Authorizer(Map.of(role, Set.of(enterSchool)));

        User user = new User("pooh","🐻", role);
        ActionContext context = new ActionContext(user, List.of(user), Areas.ROOM, Set.of());

        assertFalse(authorizer.authorize(user, PermissionTypes.ENTER_ROOM, context));
    }

    @Test
    public void authorizeForbidsWhenConditionIsNotSatisfied() {
        Role role = new SchoolRoleImpl(Roles.TEACHER);
        Permission enterCabin = new SchoolPermissionImpl(PermissionTypes.ENTER_CABIN,
                List.of(context -> false));
        Authorizer authorizer = new Authorizer(Map.of(role, Set.of(enterCabin)));

        User user = new User("piglet","🐷", role);
        ActionContext context = new ActionContext(user, List.of(user), Areas.CABIN, Set.of());

        assertFalse(authorizer.authorize(user, PermissionTypes.ENTER_CABIN, context));
    }
}
