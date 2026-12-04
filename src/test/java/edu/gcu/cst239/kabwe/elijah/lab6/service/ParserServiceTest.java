

package edu.gcu.cst239.kabwe.elijah.lab6.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class ParserServiceTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DataService dataService = new DataService();
    private final ParserService parserService = new ParserService(dataService);

    @Test
    void addSupportsStringIdsAndRejectsDuplicates() throws Exception {
        JsonNode added = objectMapper.readTree(parserService.handleCommand("ADD user-1 Alice 25"));
        JsonNode duplicate = objectMapper.readTree(parserService.handleCommand("ADD user-1 Bob 30"));

        assertEquals("user-1", added.get("id").asText());
        assertEquals("Duplicate id", duplicate.get("error").asText());
        assertEquals(1, dataService.getPeople().size());
    }

    @Test
    void findMatchesNamesWithoutCaseSensitivity() throws Exception {
        parserService.handleCommand("ADD user-1 Alice 25");

        JsonNode result = objectMapper.readTree(parserService.handleCommand("FIND ali"));

        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).get("name").asText());
    }
}
