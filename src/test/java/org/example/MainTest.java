package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Stream;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertTrue;

public class MainTest {
    @BeforeEach
    void resetState() throws Exception {
        clearField("people");
        clearField("invertedIndex");

        addPerson("John Smith john@mail.com");
        addPerson("Anna Brown anna@mail.com");
        addPerson("Bob White bob@mail.com");
    }

    private void clearField(String fieldName) throws Exception {
        Field field = Main.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(null);

        if (value instanceof Collection)
            ((Collection<?>) value).clear();
        if (value instanceof Map)
            ((Map<?, ?>) value).clear();
    }

    private void addPerson(String person) throws Exception {
        Field peopleField = Main.class.getDeclaredField("people");
        peopleField.setAccessible(true);
        List<String> people = (List<String>) peopleField.get(null);

        Field indexField = Main.class.getDeclaredField("invertedIndex");
        indexField.setAccessible(true);
        Map<String, Set<Integer>> index =
                (Map<String, Set<Integer>>) indexField.get(null);

        int idx = people.size();
        people.add(person);

        for (String word : person.split("\\s+")) {
            String key = word.toLowerCase();
            index.putIfAbsent(key, new HashSet<>());
            index.get(key).add(idx);
        }
    }

    private Set<Integer> invokeSearch(String method, String... words) throws Exception {
        Method m = Main.class.getDeclaredMethod(method, String[].class);
        m.setAccessible(true);
        return (Set<Integer>) m.invoke(null, (Object) words);
    }
    @ParameterizedTest
    @CsvSource({
            "john, 1",
            "anna, 1",
            "john smith, 1",
            "john brown, 0",
            "xyz, 0"
    })
    void searchAll_tests(String input, int expectedSize) throws Exception {
        String[] words = input.split(" ");
        Set<Integer> result = invokeSearch("searchAll", words);
        assertEquals(expectedSize, result.size());
    }


    @ParameterizedTest
    @CsvSource({
            "john, 1",
            "john anna, 2",
            "bob anna, 2",
            "xyz, 0"
    })
    void searchAny_tests(String input, int expectedSize) throws Exception {
        String[] words = input.split(" ");
        Set<Integer> result = invokeSearch("searchAny", words);
        assertEquals(expectedSize, result.size());
    }

    @ParameterizedTest
    @CsvSource({
            "john, 2",
            "anna, 2",
            "john anna, 1",
            "xyz, 3"
    })
    void searchNone_tests(String input, int expectedSize) throws Exception {
        String[] words = input.split(" ");
        Set<Integer> result = invokeSearch("searchNone", words);
        assertEquals(expectedSize, result.size());
    }


    static Stream<Arguments> complexCases() {
        return Stream.of(
                Arguments.of("searchAll", new String[]{"john", "smith"}, 1),
                Arguments.of("searchAny", new String[]{"john", "anna"}, 2),
                Arguments.of("searchNone", new String[]{"john"}, 2)
        );
    }

    @ParameterizedTest
    @MethodSource("complexCases")
    void genericSearchTests(String method, String[] words, int expectedSize) throws Exception {
        Set<Integer> result = invokeSearch(method, words);
        assertEquals(expectedSize, result.size());
    }
}
