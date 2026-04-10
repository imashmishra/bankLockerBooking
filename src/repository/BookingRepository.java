package repository;

import models.Booking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingRepository {
    private final Map<String, Booking> map = new HashMap<>();

    public void save(Booking booking){
        map.put(booking.getBookingId(), booking);
    }

    public Booking get(String bookingId){
        return map.get(bookingId);
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(map.values());
    }
}
