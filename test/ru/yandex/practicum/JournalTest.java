package ru.yandex.practicum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JournalTest {
    private Journal journal;

    @BeforeEach
    public void beforeEach() {
        journal = new Journal();
    }

    @Test
    public void shouldAddValidMark() {
        boolean addedMark = journal.addMark("roo", 5);

        assertTrue(addedMark);
        assertEquals(List.of(5), journal.getStudentMarks("roo"));
    }

    @Test
    public void shouldNotAddInvalidMark() {
        boolean addedMark = journal.addMark("roo", 8);

        assertFalse(addedMark);
        assertEquals(List.of(), journal.getStudentMarks("roo"));
    }

    @Test
    public void shouldAddSeveralValidMarks() {
        boolean addedMark1 = journal.addMark("roo", 4);
        boolean addedMark2 = journal.addMark("roo", 3);

        assertTrue(addedMark1);
        assertTrue(addedMark2);

        assertEquals(List.of(4, 3), journal.getStudentMarks("roo"));
    }

    @Test
    public void boundaryMarksAreChecked() {
        assertTrue(journal.addMark("roo", 1));
        assertTrue(journal.addMark("roo", 5));
        assertFalse(journal.addMark("roo", 0));
        assertFalse(journal.addMark("roo", -3));
    }

    @Test
    public void marksDoNotMix() {
        journal.addMark("roo", 5);
        journal.addMark("piglet", 4);

        assertEquals(List.of(5), journal.getStudentMarks("roo"));
        assertEquals(List.of(4), journal.getStudentMarks("piglet"));
    }
}
