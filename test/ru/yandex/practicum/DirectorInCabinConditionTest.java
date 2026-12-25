package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.impl.DirectorInCabinCondition;
import ru.yandex.practicum.impl.SchoolRoleImpl;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DirectorInCabinConditionTest {
    private final DirectorInCabinCondition condition = new DirectorInCabinCondition();
    private User owl;
    private User piglet;

    @BeforeEach
    public void beforeEach() {
        owl = new User("owl", "🦉" , new SchoolRoleImpl(Roles.CHIEF));
        piglet = new User("piglet", "🐷" , new SchoolRoleImpl(Roles.TEACHER));

    }

    @Test
    public void satisfiedWhenDirectorIsInCabin() {
        owl.enterArea(Areas.SCHOOL);
        owl.enterArea(Areas.CABIN);
        piglet.enterArea(Areas.SCHOOL);

        ActionContext context = new ActionContext(piglet, List.of(owl, piglet), Areas.CABIN, Set.of());
        assertTrue(condition.isSatisfied(context));
    }

    @Test
    public void notSatisfiedWhenDirectorIsNotInCabin() {
        owl.enterArea(Areas.SCHOOL);
        piglet.enterArea(Areas.SCHOOL);

        ActionContext context = new ActionContext(piglet, List.of(owl, piglet), Areas.CABIN, Set.of());
        assertFalse(condition.isSatisfied(context));
    }

    @Test
    public void notSatisfiedWhenDirectorIsInClass() {
        owl.enterArea(Areas.SCHOOL);
        owl.enterArea(Areas.CLASS_A);
        piglet.enterArea(Areas.SCHOOL);

        ActionContext context = new ActionContext(piglet, List.of(owl, piglet), Areas.CABIN, Set.of());
        assertFalse(condition.isSatisfied(context));
    }
}
