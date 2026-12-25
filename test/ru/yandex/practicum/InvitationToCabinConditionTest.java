package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.impl.InvitationToCabinCondition;
import ru.yandex.practicum.impl.SchoolRoleImpl;

import javax.swing.*;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InvitationToCabinConditionTest {
    private final InvitationToCabinCondition condition = new InvitationToCabinCondition();
    private User piglet;

    @BeforeEach
    public void beforeEach() {
        piglet = new User("piglet", "🐷" , new SchoolRoleImpl(Roles.TEACHER));
    }

    @Test
    public void satisfiedWhenUserIsInvited() {
        ActionContext context = new ActionContext(piglet, List.of(piglet), Areas.CABIN, Set.of("piglet"));

        assertTrue(condition.isSatisfied(context));
    }

    @Test
    public void notSatisfiedWhenNoInvitation() {
        ActionContext context = new ActionContext(piglet, List.of(piglet), Areas.CABIN, Set.of());

        assertFalse(condition.isSatisfied(context));
    }

    @Test
    public void notSatisfiedWhenAnotherUserIsInvited() {
        ActionContext context = new ActionContext(piglet, List.of(piglet), Areas.CABIN, Set.of("eeyore"));

        assertFalse(condition.isSatisfied(context));
    }
}
