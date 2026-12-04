package edu.gcu.cst239.kabwe.elijah.lab6.service;

import edu.gcu.cst239.kabwe.elijah.lab6.model.Person;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DataService {
    private final List<Person> people = new ArrayList<>();

    public synchronized boolean addPerson(Person person) {
        for (Person existing : people) {
            if (Objects.equals(existing.getId(), person.getId())) {
                return false;
            }
        }
        return people.add(person);
    }

    public synchronized boolean deletePersonById(String id) {
        return people.removeIf(person -> Objects.equals(id, person.getId()));
    }

    public synchronized Person getPersonById(String id) {
        for (Person person : people) {
            if (Objects.equals(id, person.getId())) {
                return person;
            }
        }
        return null;
    }

    public synchronized List<Person> getPeople() {
        return new ArrayList<>(people);
    }
}