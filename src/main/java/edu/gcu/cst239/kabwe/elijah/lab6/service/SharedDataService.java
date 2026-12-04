package edu.gcu.cst239.kabwe.elijah.lab6.service;

import java.util.ArrayList;
import java.util.List;

import edu.gcu.cst239.kabwe.elijah.lab6.model.Person;

public class SharedDataService {
    private final List<Person> people = new ArrayList<>();

    public synchronized void addPerson(Person person) {
        people.add(person);
    }

    public synchronized boolean deletePersonById(String id) {
        return people.removeIf(person -> id.equals(person.getId()));
    }

    public synchronized Person getPersonById(String id) {
        for (Person person : people) {
            if (id.equals(person.getId())) {
                return person;
            }
        }
        return null;
    }

    public synchronized List<Person> getPeople() {
        return new ArrayList<>(people);
    }
}
