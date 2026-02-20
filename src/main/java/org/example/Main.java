package org.example;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final Map<String, Set<Integer>> invertedIndex = new HashMap<>();
    private static final List<String> people = new ArrayList<>();

    public static void main(String[] args) throws FileNotFoundException {

        loadData(args);

        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            String option = scanner.nextLine();

            switch (option) {
                case "1":
                    search(scanner);
                    break;
                case "2":
                    printAll();
                    break;
                case "0":
                    System.out.println("Bye!");
                    return;
                default:
                    System.out.println("Incorrect option! Try again.");
            }
        }
    }

    private static void loadData(String[] args) throws FileNotFoundException {
        if (args.length >= 2 && args[0].equals("--data")) {
            Scanner fileScanner = new Scanner(new File(args[1]));
            int index = 0;

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                people.add(line);

                for (String word : line.split("\\s+")) {
                    String key = word.toLowerCase();
                    invertedIndex.putIfAbsent(key, new HashSet<>());
                    invertedIndex.get(key).add(index);
                }

                index++;
            }

            fileScanner.close();
        }
    }

    private static void printMenu() {
        System.out.println("=== Menu ===");
        System.out.println("1. Find a person");
        System.out.println("2. Print all persons");
        System.out.println("0. Exit");
    }


    private static void search(Scanner scanner) {
        System.out.println("Select a matching strategy: ALL, ANY, NONE");
        String strategy = scanner.nextLine();

        System.out.println("Enter a name or email to search all suitable people.");
        String[] queryWords = scanner.nextLine().toLowerCase().split("\\s+");

        Set<Integer> result = switch (strategy) {
            case "ALL" -> searchAll(queryWords);
            case "ANY" -> searchAny(queryWords);
            case "NONE" -> searchNone(queryWords);
            default -> new HashSet<>();
        };

        printResults(result);
    }

    private static Set<Integer> searchAll(String[] words) {
        Set<Integer> result = new HashSet<>();

        if (words.length == 0) {
            return result;
        }

        // Start with first word result
        result.addAll(invertedIndex.getOrDefault(words[0], new HashSet<>()));

        // Intersect with remaining words
        for (int i = 1; i < words.length; i++) {
            result.retainAll(invertedIndex.getOrDefault(words[i], new HashSet<>()));
        }

        return result;
    }

    private static Set<Integer> searchAny(String[] words) {
        Set<Integer> result = new HashSet<>();

        for (String word : words) {
            result.addAll(invertedIndex.getOrDefault(word, new HashSet<>()));
        }

        return result;
    }

    private static Set<Integer> searchNone(String[] words) {
        Set<Integer> result = new HashSet<>();

        // Start with all indexes
        for (int i = 0; i < people.size(); i++) {
            result.add(i);
        }

        // Remove indexes that match ANY word
        for (String word : words) {
            result.removeAll(invertedIndex.getOrDefault(word, new HashSet<>()));
        }

        return result;
    }

    private static void printResults(Set<Integer> result) {
        if (result.isEmpty()) {
            System.out.println("No matching people found.");
        } else {
            System.out.println(result.size() + " persons found:");
            for (int index : result) {
                System.out.println(people.get(index));
            }
        }
    }

    private static void printAll() {
        System.out.println("=== List of people ===");
        for (String person : people) {
            System.out.println(person);
        }
    }
}