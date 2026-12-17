package ru.edu.pr05;

import java.time.LocalDate;
import java.time.DayOfWeek;

public class BusinessTrip {
    private static final int MIN_REJECTION_LENGTH = 10;

    private final String id;
    private final LocalDate start;
    private final LocalDate end;
    private TripStatus status = TripStatus.DRAFT;
    private String rejectionReason;

    public BusinessTrip(String id, LocalDate start, LocalDate end) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is null or blank");
        }
        if (start == null || end == null || start.isAfter(end)) {
            throw new IllegalArgumentException("start must be <= end");
        }
        this.id = id;
        this.start = start;
        this.end = end;
    }

    public void submit() {
        submit(LocalDate.now());
    }

    public void submit(LocalDate today) {
        requireStatus(TripStatus.DRAFT, TripStatus.SUBMITTED);
        if (!addIsWeekday(today)) {
            throw new IllegalStateException("Отправить заявку можно только в будний день");
        }
        status = TripStatus.SUBMITTED;
    }

    public void approve() {
        requireStatus(TripStatus.SUBMITTED, TripStatus.APPROVED);
        status = TripStatus.APPROVED;
    }

    public void reject(String reason) {
        requireStatus(TripStatus.SUBMITTED, TripStatus.REJECTED);
        if (reason == null || reason.isBlank() || reason.length() < MIN_REJECTION_LENGTH) {
            throw new IllegalArgumentException("rejectionReason must be at least "
                    + MIN_REJECTION_LENGTH + " characters");
        }
        rejectionReason = reason;
        status = TripStatus.REJECTED;
    }

    public void cancel() {
        if (status != TripStatus.DRAFT && status != TripStatus.SUBMITTED
                && status != TripStatus.APPROVED) {
            throw transitionError(TripStatus.CANCELLED);
        }
        status = TripStatus.CANCELLED;
    }

    public void complete(LocalDate today) {
        requireStatus(TripStatus.APPROVED, TripStatus.COMPLETED);
        if (today == null) {
            throw new IllegalArgumentException("today is null");
        }
        if (today.isBefore(end)) {
            throw new IllegalStateException("complete возможен с " + end);
        }
        status = TripStatus.COMPLETED;
    }

    public static boolean addIsWeekday(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("date is null");
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
    }

    private void requireStatus(TripStatus required, TripStatus next) {
        if (status != required) {
            throw transitionError(next);
        }
    }

    private IllegalStateException transitionError(TripStatus next) {
        return new IllegalStateException("Ошибка перехода: " + status + " → " + next + " недопустим");
    }

    public String getId() {
        return id;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public TripStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }
}
