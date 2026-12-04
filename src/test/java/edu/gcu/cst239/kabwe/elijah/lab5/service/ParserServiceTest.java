package edu.gcu.cst239.kabwe.elijah.lab5.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.gcu.cst239.kabwe.elijah.lab5.model.Person;

class ParserServiceTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DataService dataService = new DataService(List.of(
            new Person(1, "Alice", 25),
            new Person(2, "Bob", 30),
            new Person(3, "Charlie", 35)
    ));
    private final ParserService parserService = new ParserService(dataService);

    @Test
    void allReturnEveryPerson() throws Exception {
        JsonNode result = objectMapper.readTree(parserService.processMessage("ALL"));
        assertEquals(3, result.size());
    }

    @Test
    void getReturnsMatchingPerson() throws Exception {
        JsonNode result = objectMapper.readTree(parserService.processMessage("GET 1"));
        assertEquals("Alice", result.get("name").asText());
    }

    @Test
    void deleteRemovesPerson() throws Exception {
        JsonNode result = objectMapper.readTree(parserService.processMessage("DELETE 1"));
        assertTrue(result.isEmpty() || result.get("id").asInt() == 1);
    }

    @Test
    void findReturnsMatchingPeopleCaseInsensitive() throws Exception {
        JsonNode result = objectMapper.readTree(parserService.processMessage("FIND alice"));
        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).get("name").asText());
    }

    @Test
    void findRequiresAName() throws Exception {
        JsonNode result = objectMapper.readTree(parserService.processMessage("FIND"));
        assertEquals("Usage: FIND name", result.get("error").asText());
    }

    @Test
    void addRejectsDuplicateIds() throws Exception {
        JsonNode result = objectMapper.readTree(parserService.processMessage("ADD 1 Alex 28"));
        assertEquals("Duplicate id", result.get("error").asText());
        assertEquals(3, dataService.getPeople().size());
    }

    @Test
    void commandsRejectExtraArgumentsAndInvalidNumbers() throws Exception {
        JsonNode extraArgument = objectMapper.readTree(parserService.processMessage("GET 1 extra"));
        JsonNode invalidNumber = objectMapper.readTree(parserService.processMessage("GET x"));

        assertEquals("Usage: GET id", extraArgument.get("error").asText());
        assertEquals("Invalid id", invalidNumber.get("error").asText());
    }
}
