package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.impl.SecureStateImpl;

import static org.junit.jupiter.api.Assertions.*;

class SecureStateImplTest {
    private SecureStateImpl state;

    @BeforeEach
    public void beforeEach() {
        state = new SecureStateImpl();
    }

    private boolean areaContains(String area, String login) {
        for (Object line : state.getAreaList()) {
            String text = line.toString();
            if (text.startsWith(area + ":") && text.contains(login)) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void teacherDoesNotEnterCabinWithoutDirectorAndInvitation() {
        assertEquals("owl", state.doAction("login", "owl", "7&"));
        state.doAction("owl", "E", "1");
        state.doAction("owl", "E", "2");
        assertTrue(areaContains("CABIN", "owl"));

        state.doAction("owl", "L");
        assertFalse(areaContains("CABIN", "owl"));
        assertTrue(areaContains("SCHOOL", "owl"));

        state.doAction("owl", "Q");

        assertEquals("eeyore", state.doAction("login", "eeyore", "4$"));
        state.doAction("eeyore", "E", "1");
        state.doAction("eeyore", "E", "2");
        assertFalse(areaContains("CABIN", "eeyore"));
        assertTrue(areaContains("SCHOOL", "eeyore"));
    }

    @Test
    public void teacherDoesNotEnterCabinWithoutInvitation() {
        state.doAction("owl", "E", "1");
        state.doAction("owl", "E", "2");
        assertTrue(areaContains("CABIN", "owl"));

        state.doAction("eeyore", "E", "1");
        state.doAction("eeyore", "E", "2");
        assertFalse(areaContains("CABIN", "eeyore"));
    }

    @Test
    public void teacherEntersCabinOnlyWithDirectorAndInvitation() {
        state.doAction("owl", "E", "1");
        state.doAction("owl", "E", "2");
        assertTrue(areaContains("CABIN", "owl"));

        state.doAction("eeyore", "E", "1");
        state.doControl(new String[]{"1", "eeyore"});
        state.doAction("eeyore", "E", "2");
        assertTrue(areaContains("CABIN", "eeyore"));
    }
}
