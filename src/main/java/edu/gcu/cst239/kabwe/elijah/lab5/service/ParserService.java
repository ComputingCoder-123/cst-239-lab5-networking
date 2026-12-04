package edu.gcu.cst239.kabwe.elijah.lab5.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import edu.gcu.cst239.kabwe.elijah.lab5.model.Person;

import java.util.Locale;

public class ParserService {
    private final DataService dataService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ParserService(DataService dataService) {
        this.dataService = dataService;
    }

    public String processMessage(String message) {
        if (message == null || message.isBlank()) {
            return error("Command is required");
        }
        String[] parts = message.trim().split("\\s+");
        String command = parts[0].toUpperCase(Locale.ROOT);
        try {
            return switch (command) {
                case "ALL" -> json(dataService.getPeople());
                case "GET" -> processGet(parts);
                case "ADD" -> processAdd(parts);
                case "DELETE" -> processDelete(parts);
                case "FIND" -> processFind(parts);
                default -> error("Unknown command: " + command);
            };
        } catch (IllegalArgumentException ex) {
            return error(ex.getMessage());
        }
    }

    private String processGet(String[] parts) {
        requireLength(parts, 2, "Usage: GET id");
        Person person = dataService.getPerson(parseInt(parts[1], "Invalid id"));
        return json(person);
    }

    private String processAdd(String[] parts) {
        requireLength(parts, 4, "Usage: ADD id name age");
        Person person = new Person(
            parseInt(parts[1], "Invalid id"),
            parts[2],
            parseInt(parts[3], "Invalid age"));
        if (!dataService.addPerson(person)) {
            return error("Duplicate id");
        }
        return json(person);
    }

    private String processDelete(String[] parts) {
        requireLength(parts, 2, "Usage: DELETE id");
        Person person = dataService.deletePerson(parseInt(parts[1], "Invalid id"));
        return json(person);
    }

    private String processFind(String[] parts) {
        requireLength(parts, 2, "Usage: FIND name");
        return json(dataService.findByName(parts[1]));
    }

    private int parseInt(String value, String errorMessage) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private void requireLength(String[] parts, int expected, String usage) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(usage);
        }
    }

    private String json(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException ex) {
            return error("JSON serialization error");
        }
    }

    private String error(String message) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("error", message);
        return node.toString();
    }
}
