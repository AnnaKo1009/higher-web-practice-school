package ru.yandex.practicum;

import java.util.*;

public class Journal {
    private final Map<String, List<Integer>> marksByStudent = new LinkedHashMap<>();
    private static final int MIN_MARK = 1;
    private static final int MAX_MARK = 5;


    public boolean addMark(String studentLogin, int mark) {
        if (mark > MAX_MARK || mark < MIN_MARK) {
            return false;
        }
        List<Integer> marks = marksByStudent.computeIfAbsent(studentLogin, k -> new ArrayList<>());
        marks.add(mark);
        return true;
    }

    public List<Integer> getStudentMarks(String studentLogin) {
        List<Integer> list = marksByStudent.get(studentLogin);
        return list == null ? List.of() : List.copyOf(list);

    }

    public Map<String, List<Integer>> getAllMarks() {
        Map<String, List<Integer>> copy = new LinkedHashMap<>();
        for (Map.Entry<String, List<Integer>> pair : marksByStudent.entrySet()) {
            copy.put(pair.getKey(), List.copyOf(pair.getValue()));
        }
        return copy;
    }

    public boolean isEmpty() {
        return marksByStudent.isEmpty();
    }

    public Integer parseMark(String mark) {
        try {
            return Integer.parseInt(mark.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}