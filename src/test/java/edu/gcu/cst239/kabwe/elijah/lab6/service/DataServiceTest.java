package edu.gcu.cst239.kabwe.elijah.lab6.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.gcu.cst239.kabwe.elijah.lab6.model.Person;

class DataServiceTest {

    private DataService dataService;

    @BeforeEach
    void setUp() {
        dataService = new DataService();
    }

    @Test
    void addsAndRetrievesPersonById() {
        Person alice = new Person("user-1", "Alice", 25);
        assertTrue(dataService.addPerson(alice));

        Person found = dataService.getPersonById("user-1");
        assertNotNull(found);
        assertEquals("Alice", found.getName());
        assertEquals(25, found.getAge());
    }

    @Test
    void rejectsDuplicateId() {
        Person first = new Person("user-1", "Alice", 25);
        Person duplicate = new Person("user-1", "Bob", 30);

        assertTrue(dataService.addPerson(first));
        assertFalse(dataService.addPerson(duplicate));
        assertEquals(1, dataService.getPeople().size());
    }

    @Test
    void deletesPersonById() {
        dataService.addPerson(new Person("user-1", "Alice", 25));

        assertTrue(dataService.deletePersonById("user-1"));
        assertNull(dataService.getPersonById("user-1"));
        assertTrue(dataService.getPeople().isEmpty());
    }

    @Test
    void getPeopleReturnsDefensiveCopy() {
        dataService.addPerson(new Person("user-1", "Alice", 25));

        List<Person> snapshot = dataService.getPeople();
        snapshot.clear();

        assertEquals(1, dataService.getPeople().size());
    }
}