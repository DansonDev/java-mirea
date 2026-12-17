package ru.edu.pr10;

import java.util.ArrayList;
import java.util.List;

public class BookingRepository {
    private final List<Booking> data = new ArrayList<>();

    public void save(Booking b) {
        data.add(b);
    }

    public List<Booking> findByRoom(String r) {
        return data.stream().filter(b -> b.roomId().equals(r)).toList();
    }

    List<Booking> findAll() {
        return List.copyOf(data);
    }
}
