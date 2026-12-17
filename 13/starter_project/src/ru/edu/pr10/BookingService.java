package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingService {
    private static final int MIN_MINUTES = 15;
    private final int bufferMinutes;
    private final BookingRepository repo;

    public BookingService(BookingRepository r) {
        this(r, 20);
    }

    BookingService(BookingRepository r, int bufferMinutes) {
        repo = r;
        this.bufferMinutes = bufferMinutes;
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
        if (duration.toMinutes() < MIN_MINUTES || duration.compareTo(Duration.ofHours(8)) > 0) {
            throw new IllegalArgumentException("R2: duration must be between "
                    + MIN_MINUTES + " minutes and 8 hours");
        }
        if (start.isBefore(now)) {
            throw new IllegalArgumentException("R5: booking cannot start in the past");
        }
        Booking conflict = findConflict(room, start, end);
        if (conflict != null) {
            throw new IllegalArgumentException("R3: room is not available, id=" + conflict.id());
        }
        if (!hasBuffer(room, start, end)) {
            throw new IllegalArgumentException("R3: room is not available");
        }
        Booking booking = new Booking(id, room, start, end);
        repo.save(booking);
        return booking;
    }

    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        return findConflict(room, start, end) == null && hasBuffer(room, start, end);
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

    private boolean hasBuffer(String room, LocalDateTime start, LocalDateTime end) {
        for (Booking b : repo.findByRoom(room)) {
            if (start.isBefore(b.end().plusMinutes(bufferMinutes))
                    && end.isAfter(b.start().minusMinutes(bufferMinutes))) {
                return false;
            }
        }
        return true;
    }

    public double addUtilization(String room, LocalDate date) {
        Duration busy = Duration.ZERO;
        for (Booking b : repo.findByRoom(room)) {
            if (b.start().toLocalDate().equals(date)) {
                busy = busy.plus(b.duration());
            }
        }
        Duration day = Duration.ofMinutes(1440);
        if (busy.compareTo(day) >= 0) {
            return 1.0;
        }
        return busy.toNanos() / (double) day.toNanos();
    }
}
