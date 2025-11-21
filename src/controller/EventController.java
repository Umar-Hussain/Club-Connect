package controller;

import model.*;
import util.DataManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class EventController {
    private DataManager dataManager;

    public EventController() {
        this.dataManager = DataManager.getInstance();
    }

    public List<Event> getAllEvents() {
        return dataManager.getEvents();
    }

    public List<Event> searchEvents(String query) {
        return dataManager.getEvents().stream()
                .filter(e -> e.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        e.getHostClub().getName().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

    public String registerForEvent(Student student, Event event) {
        if (event.getRegistered().contains(student)) {
            return "ALREADY_REGISTERED";
        }

        if (event.getRegistered().size() < event.getCapacity()) {
            event.getRegistered().add(student);
            return "REGISTERED";
        } else {
            if (!event.getWaitlist().contains(student)) {
                event.getWaitlist().add(student);
                return "WAITLISTED";
            } else {
                return "ALREADY_WAITLISTED";
            }
        }
    }

    public boolean createEvent(String title, Club club, LocalDateTime dateTime,
                               String venue, int capacity, String description) {
        Event event = new Event(title, club, dateTime, venue, capacity, description);
        dataManager.addEvent(event);
        return true;
    }

    public List<Event> getEventsByClub(Club club) {
        return dataManager.getEvents().stream()
                .filter(e -> e.getHostClub().equals(club))
                .collect(Collectors.toList());
    }
}