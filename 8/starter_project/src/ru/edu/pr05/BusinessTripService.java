package ru.edu.pr05;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BusinessTripService {
    private final List<BusinessTrip> trips = new ArrayList<>();

    public BusinessTrip create(String id, LocalDate start, LocalDate end) {
        BusinessTrip trip = new BusinessTrip(id, start, end);
        for (BusinessTrip savedTrip : trips) {
            if (savedTrip.getId().equals(trip.getId())) {
                throw new IllegalArgumentException("Заявка уже существует: " + id);
            }
        }
        trips.add(trip);
        return trip;
    }

    public List<BusinessTrip> findByStatus(TripStatus status) {
        List<BusinessTrip> found = new ArrayList<>();
        for (BusinessTrip trip : trips) {
            if (trip.getStatus() == status) {
                found.add(trip);
            }
        }
        return found;
    }
}
