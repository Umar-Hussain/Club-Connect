package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Event {
    private String title;
    private String venue;
    private String description;
    private Club hostClub;
    private LocalDateTime dateTime;
    private int capacity;
    private List<Student> registered;
    private List<Student> waitlist;

    public Event(String title, Club club, LocalDateTime dateTime,
                 String venue, int capacity, String description) {
        this.title = title;
        this.hostClub = club;
        this.dateTime = dateTime;
        this.venue = venue;
        this.capacity = capacity;
        this.description = description;
        this.registered = new ArrayList<>();
        this.waitlist = new ArrayList<>();
    }

    public String getTitle() { return title; }
    public Club getHostClub() { return hostClub; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getVenue() { return venue; }
    public int getCapacity() { return capacity; }
    public String getDescription() { return description; }
    public List<Student> getRegistered() { return registered; }
    public List<Student> getWaitlist() { return waitlist; }

    public void setTitle(String title) { this.title = title; }
    public void setVenue(String venue) { this.venue = venue; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setDescription(String description) { this.description = description; }
}