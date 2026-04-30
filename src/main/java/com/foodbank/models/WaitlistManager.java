package com.foodbank.models;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class WaitlistManager {
    private final int capacity;
    private final List<String> reservations;
    private final Deque<String> waitlist;

    public WaitlistManager(int capacity) {
        this.capacity = capacity;
        this.reservations = new ArrayList<>();
        this.waitlist = new ArrayDeque<>();
    }

    public ReservationOutcome addPerson(String name) {
        if (reservations.size() < capacity) {
            reservations.add(name);
            return ReservationOutcome.RESERVED;
        }
        waitlist.offer(name);
        return ReservationOutcome.WAITLISTED;
    }

    public void removeReservation(String name) {
        if (reservations.remove(name) && !waitlist.isEmpty()) {
            reservations.add(waitlist.poll());
        }
    }

    public int getCapacity() {
        return capacity;
    }

    public int getReservationCount() {
        return reservations.size();
    }

    public int getSpotsRemaining() {
        return Math.max(capacity - reservations.size(), 0);
    }

    public int getWaitlistSize() {
        return waitlist.size();
    }

    public List<String> getReservations() {
        return List.copyOf(reservations);
    }

    public List<String> getWaitlistNames() {
        return List.copyOf(waitlist);
    }
}
