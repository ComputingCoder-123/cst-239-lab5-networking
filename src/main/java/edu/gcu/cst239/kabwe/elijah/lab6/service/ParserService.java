package edu.gcu.cst239.kabwe.elijah.lab6.service;

import java.util.List;
import java.util.Locale;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import edu.gcu.cst239.kabwe.elijah.lab6.model.Person;

public class ParserService {
    private final DataService dataService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ParserService(DataService dataService) {
        this.dataService = dataService;
    }

    public String handleCommand(String message) {
        if (message == null || message.isBlank()) {
            return error("Command is required");
        }

        String[] parts = message.trim().split("\\s+");
        String command = parts[0].toUpperCase(Locale.ROOT);

        try {
            return switch (command) {
                case "ALL" -> json(dataService.getPeople());
                case "GET" -> getPerson(parts);
                case "ADD" -> addPerson(parts);
                case "DELETE" -> deletePerson(parts);
                case "FIND" -> findPeople(parts);
                default -> error("Unknown command: " + command);
            };
        } catch (IllegalArgumentException exception) {
            return error(exception.getMessage());
        }
    }

    private String getPerson(String[] parts) {
        requireLength(parts, 2, "Usage: GET id");
        return json(dataService.getPersonById(parts[1]));
    }

    private String addPerson(String[] parts) {
        requireLength(parts, 4, "Usage: ADD id name age");
        Person person = new Person(parts[1], parts[2], parseAge(parts[3]));
        if (!dataService.addPerson(person)) {
            return error("Duplicate id");
        }
        return json(person);
    }

    private String deletePerson(String[] parts) {
        requireLength(parts, 2, "Usage: DELETE id");
        Person person = dataService.getPersonById(parts[1]);
        dataService.deletePersonById(parts[1]);
        return json(person);
    }

    private String findPeople(String[] parts) {
        requireLength(parts, 2, "Usage: FIND name");
        String query = parts[1].toLowerCase(Locale.ROOT);
        List<Person> matches = dataService.getPeople().stream()
                .filter(person -> person.getName().toLowerCase(Locale.ROOT).contains(query))
                .toList();
        return json(matches);
    }

    private int parseAge(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid age");
        }
    }

    private void requireLength(String[] parts, int expected, String usage) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(usage);
        }
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            return error("JSON serialization error");
        }
    }

    private String error(String message) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("error", message);
        return node.toString();
    }
}
