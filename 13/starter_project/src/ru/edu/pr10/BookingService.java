package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class BookingService {
    private static final int MIN_MINUTES = 15;
    private final int maxHours;
    private final BookingRepository repo;

    public BookingService(BookingRepository r) {
        this(r, 10);
    }

    BookingService(BookingRepository r, int maxHours) {
        repo = r;
        this.maxHours = maxHours;
    }

    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (id == null || id.isBlank() || room == null || room.isBlank()) {
            throw new IllegalArgumentException("Нужны номер брони и комната");
        }
        if (start == null || end == null || now == null) {
            throw new IllegalArgumentException("Не задано время");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("R1: end must be after start");
        }
        Duration duration = Duration.between(start, end);
        if (duration.toMinutes() < MIN_MINUTES || duration.compareTo(Duration.ofHours(maxHours)) > 0) {
            throw new IllegalArgumentException("R2: duration must be between "
                    + MIN_MINUTES + " minutes and " + maxHours + " hours");
        }
        if (start.isBefore(now)) {
            throw new IllegalArgumentException("R5: booking cannot start in the past");
        }
        Booking conflict = findConflict(room, start, end);
        if (conflict != null) {
            throw new IllegalArgumentException("R3: room is not available, id=" + conflict.id());
        }
        Booking booking = new Booking(id, room, start, end);
        repo.save(booking);
        return booking;
    }

    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        return findConflict(room, start, end) == null;
    }

    private Booking findConflict(String room, LocalDateTime start, LocalDateTime end) {
        for (Booking b : repo.findByRoom(room)) {
            if (overlaps(b, start, end)) {
                return b;
            }
        }
        return null;
    }

    boolean overlaps(Booking b, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(b.end()) && b.start().isBefore(end);
    }

    public int addConflictsCount() {
        List<Booking> bookings = repo.findAll();
        int count = 0;
        for (int i = 0; i < bookings.size(); i++) {
            Booking a = bookings.get(i);
            for (int j = i + 1; j < bookings.size(); j++) {
                Booking b = bookings.get(j);
                if (a.roomId().equals(b.roomId()) && overlaps(a, b.start(), b.end())) {
                    count++;
                }
            }
        }
        return count;
    }
}
