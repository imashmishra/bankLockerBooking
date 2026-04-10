package models;

import lombok.Getter;
import lombok.Setter;
import models.enums.BookingStatus;
import models.enums.PaymentType;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class Booking {
    private final String bookingId;
    private final String userId;
    private final List<String> lockerIds;
    private final double totalPrice;
    private final Instant createdAt;

    private PaymentType paymentType;
    private BookingStatus bookingStatus;

    public Booking(String bookingId, String userId, List<String> lockerIds, double totalPrice) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.lockerIds = lockerIds;
        this.totalPrice = totalPrice;
        this.bookingStatus = BookingStatus.CREATED;
        this.paymentType = null;
        this.createdAt = Instant.now();
    }
}