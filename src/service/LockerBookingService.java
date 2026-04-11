package service;

import factory.PaymentStrategyFactory;
import lombok.AllArgsConstructor;
import models.Booking;
import models.enums.BookingStatus;
import models.enums.LockerType;
import models.enums.PaymentType;
import models.locker.Locker;
import repository.BookingRepository;
import repository.LockerRepository;
import strategy.locking.LockProvider;
import strategy.payment.PaymentStrategy;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@AllArgsConstructor
public class LockerBookingService {
    private final LockProvider lockProvider;
    private final BookingRepository bookingRepository;
    private final LockerRepository lockerRepository;

    private static final long LOCK_TTL = 5000L;
    private static final int EXPIRY_MINUTES = 5;

    public Booking createBooking(String userId, Map<LockerType, Integer> lockersMap) {
        List<LockerType> sortedTypes = new ArrayList<>(lockersMap.keySet());
        Collections.sort(sortedTypes);

        List<String> successfullyAcquiredLocks = new ArrayList<>();
        List<Locker> selectedLockers = new ArrayList<>();
        double totalPrice = 0;

        try {
            // 1. Acquire Locks (Crucial to prevent race conditions during search)
            for (LockerType type : sortedTypes) {
                String lockKey = "LOCK_TYPE_" + type.name();
                if (lockProvider.tryLock(lockKey, userId, LOCK_TTL)) {
                    successfullyAcquiredLocks.add(lockKey);
                } else {
                    throw new RuntimeException("System busy for locker type: " + type);
                }
            }

            // 2. Search & Partial Fulfillment (Combined Step)
            for (Map.Entry<LockerType, Integer> entry : lockersMap.entrySet()) {
                // We ask the repo for UP TO the requested amount
                List<Locker> available = lockerRepository.findAvailable(entry.getKey(), entry.getValue());

                if (available.size() < entry.getValue()) {
                    System.out.println("Few lockers are unavailable, moving ahead with the available ones");
                }

                // If we find any (even if fewer than requested), we take them
                if (!available.isEmpty()) {
                    selectedLockers.addAll(available);
                }
            }

            // 3. Validation: Did we get anything at all?
            if (selectedLockers.isEmpty()) {
                throw new RuntimeException("Zero lockers available for any requested types.");
            }

            // 4. Reserve and Calculate Price
            for (Locker locker : selectedLockers) {
                locker.setLocked(true);
                locker.setOwnerId(userId);
                locker.setReservedAt(Instant.now());
                totalPrice += locker.getBasePrice() + locker.getAsPerSizePrice();
            }

            List<String> lockerIds = selectedLockers.stream()
                    .map(Locker::getId)
                    .collect(Collectors.toList());

            Booking booking = new Booking(UUID.randomUUID().toString(), userId, lockerIds, totalPrice);
            bookingRepository.save(booking);

            return booking;

        } finally {
            // 5. Release Concurrency Locks
            for (String lockKey : successfullyAcquiredLocks) {
                lockProvider.unlock(lockKey);
            }
        }
    }

    public void confirmBooking(String bookingId, PaymentType paymentType) {
        Booking booking = bookingRepository.get(bookingId);

        if (booking == null) throw new RuntimeException("Booking not found");
        if (booking.getBookingStatus() != BookingStatus.CREATED) {
            throw new RuntimeException("Booking is already processed or invalid.");
        }

        // Expiry Check
        if (Duration.between(booking.getCreatedAt(), Instant.now()).toMinutes() > EXPIRY_MINUTES) {
            handleFailure(booking);
            throw new RuntimeException("Booking expired. Lockers released.");
        }

        try {
            PaymentStrategy strategy = PaymentStrategyFactory.getStrategy(paymentType);
            if (strategy.pay(paymentType)) {
                booking.setBookingStatus(BookingStatus.CONFIRMED);
                booking.setPaymentType(paymentType);
                // Keep lockers locked as they are now officially booked
                System.out.println("Payment successful for Booking: " + bookingId);
            } else {
                handleFailure(booking);
                System.out.println("Payment failed for Booking: " + bookingId);
            }
        } catch (Exception e) {
            handleFailure(booking);
            throw e;
        }
    }

    /**
     * Background task to release lockers from expired bookings.
     */
    public void cleanupExpiredBookings() {
        System.out.println("\n--- Running Cleanup Task ---");
        List<Booking> allBookings = bookingRepository.getAllBookings();
        Instant cutoff = Instant.now().minus(Duration.ofMinutes(EXPIRY_MINUTES));

        for (Booking booking : allBookings) {
            if (booking.getBookingStatus() == BookingStatus.CREATED && booking.getCreatedAt().isBefore(cutoff)) {
                System.out.println("Expiring Ghost Booking: " + booking.getBookingId());
                handleFailure(booking);
            }
        }
    }

    private void handleFailure(Booking booking) {
        booking.setBookingStatus(BookingStatus.FAILED);
        for (String id : booking.getLockerIds()) {
            Locker locker = findLockerInRepo(id);
            if (locker != null) {
                locker.setLocked(false);
                locker.setOwnerId(null);
                locker.setReservedAt(null);
            }
        }
    }

    private Locker findLockerInRepo(String id) {
        Locker l = lockerRepository.getSmallLocker(id);
        if (l == null) l = lockerRepository.getMediumLocker(id);
        if (l == null) l = lockerRepository.getLargeLocker(id);
        return l;
    }
}