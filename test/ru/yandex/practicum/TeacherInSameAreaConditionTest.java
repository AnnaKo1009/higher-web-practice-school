package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.yandex.practicum.impl.SchoolRoleImpl;
import ru.yandex.practicum.impl.TeacherInSameAreaCondition;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TeacherInSameAreaConditionTest {

    private final TeacherInSameAreaCondition condition = new TeacherInSameAreaCondition();
    private User piglet;
    private User roo;

    @BeforeEach
    public void beforeEach() {
        piglet = new User("piglet", "🐷", new SchoolRoleImpl(Roles.TEACHER));
        roo = new User("roo", "🐭", new SchoolRoleImpl(Roles.STUDENT));

        piglet.enterArea(Areas.SCHOOL);
        roo.enterArea(Areas.SCHOOL);
    }

    @Test
    public void satisfiedWhenTeacherIsInTargetArea() {
        piglet.enterArea(Areas.CLASS_A);
        roo.enterArea(Areas.CLASS_A);

        ActionContext context = new ActionContext(roo, List.of(piglet, roo), Areas.CLASS_A, Set.of());
        assertTrue(condition.isSatisfied(context));
    }

    @Test
    public void notSatisfiedWhenTeacherIsNotInTargetArea() {
       piglet.enterArea(Areas.ROOM);
       roo.enterArea(Areas.CLASS_A);

       ActionContext context = new ActionContext(roo, List.of(piglet, roo), Areas.CLASS_A, Set.of());
       assertFalse(condition.isSatisfied(context));
    }

    @Test
    public void notSatisfiedWhenDirectorIsInTargetArea() {
        User owl = new User("owl", "🦉", new SchoolRoleImpl(Roles.CHIEF));
        owl.enterArea(Areas.SCHOOL);
        owl.enterArea(Areas.CLASS_A);

        ActionContext context = new ActionContext(roo, List.of(owl, roo), Areas.CLASS_A, Set.of());
        assertFalse(condition.isSatisfied(context));
    }

    @Test
    public void notSatisfiedWhenParentInHallAndTeacherInClass() {
        User kanga = new User("kanga", "🦘", new SchoolRoleImpl(Roles.PARENT));
        kanga.enterArea(Areas.SCHOOL);
        piglet.enterArea(Areas.CLASS_A);

        ActionContext context = new ActionContext(kanga, List.of(kanga, piglet), Areas.SCHOOL, Set.of());
        assertFalse(condition.isSatisfied(context));
    }
}
