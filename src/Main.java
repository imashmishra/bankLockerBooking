import models.*;
import models.enums.*;
import models.locker.*;
import repository.*;
import service.LockerBookingService;
import strategy.locking.*;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        // 1. Initialize Repositories and Services
        LockerRepository lockerRepository = new LockerRepository();
        BookingRepository bookingRepository = new BookingRepository();
        LockProvider lockProvider = new InMemoryLockProvider();

        LockerBookingService bookingService = new LockerBookingService(
                lockProvider, bookingRepository, lockerRepository
        );

        // 2. Seed Data
        lockerRepository.save(new SmallLocker("S1"));
        lockerRepository.save(new SmallLocker("S2"));
        lockerRepository.save(new MediumLocker("M1"));
        lockerRepository.save(new LargeLocker("L1"));

        System.out.println("--- Scenario 1: Successful Booking & Payment ---");
        try {
            Map<LockerType, Integer> req1 = new HashMap<>();
            req1.put(LockerType.SMALL, 1);

            Booking b1 = bookingService.createBooking("User_Alpha", req1);
            System.out.println("Booking Created: " + b1.getBookingId() + " Lockers: " + b1.getLockerIds());

            bookingService.confirmBooking(b1.getBookingId(), PaymentType.UPI);
            System.out.println("Final Status: " + b1.getBookingStatus());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n--- Scenario 2: Cleanup of Ghost Bookings ---");
        try {
            Map<LockerType, Integer> req2 = new HashMap<>();
            req2.put(LockerType.LARGE, 1);

            Booking b2 = bookingService.createBooking("User_Ghost", req2);
            System.out.println("Ghost Booking Created: " + b2.getBookingId());

            // We manually trigger cleanup. In a real system, the cutoff would be 5 mins.
            // To demonstrate it here, the cleanup logic would check the 'createdAt' time.
            bookingService.cleanupExpiredBookings();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n--- Scenario 3: Inventory Depletion Check ---");
        try {
            Map<LockerType, Integer> req3 = new HashMap<>();
            req3.put(LockerType.SMALL, 2); // Only S2 is available (S1 was taken by User_Alpha)

            bookingService.createBooking("User_Beta", req3);
        } catch (Exception e) {
            System.out.println("Caught Expected Error: " + e.getMessage());
        }
    }
}