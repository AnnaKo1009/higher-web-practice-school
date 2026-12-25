package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.impl.OwnChildCondition;
import ru.yandex.practicum.impl.SchoolRoleImpl;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OwnChildConditionTest {
    private final Map<String, String> parentToStudent = Map.of("kanga", "roo");
    private final OwnChildCondition condition = new OwnChildCondition(parentToStudent);
    private ActionContext context(User user, User targetUser) {
        return new ActionContext(user, List.of(user, targetUser), Areas.SCHOOL, Set.of(), targetUser);
    }

    @Test
    public void satisfiedWhenTargetIsOwnChild() {
        User kanga = new User("kanga", "🦘", new SchoolRoleImpl(Roles.PARENT));
        User roo = new User("roo", "🐭", new SchoolRoleImpl(Roles.STUDENT));

        assertTrue(condition.isSatisfied(context(kanga, roo)));
    }

    @Test
    public void notSatisfiedWhenTargetIsOtherUser() {
        User kanga = new User("kanga", "🦘", new SchoolRoleImpl(Roles.PARENT));
        User otherUser = new User("pooh", "🐻", new SchoolRoleImpl(Roles.GUARD));

        assertFalse(condition.isSatisfied(context(kanga, otherUser)));
    }

    @Test
    public void notSatisfiedWhenUserHasNoChildren() {
        User piglet = new User("piglet", "🐷", new SchoolRoleImpl(Roles.TEACHER));
        User roo = new User("roo", "🐭", new SchoolRoleImpl(Roles.STUDENT));

        assertFalse(condition.isSatisfied(context(piglet, roo)));
    }

    @Test
    public void notSatisfiedWhenTargetIsNull() {
        User kanga = new User("kanga", "🦘", new SchoolRoleImpl(Roles.PARENT));
        ActionContext cont = new ActionContext(kanga, List.of(kanga), Areas.SCHOOL, Set.of());

        assertFalse(condition.isSatisfied(cont));
    }
}
