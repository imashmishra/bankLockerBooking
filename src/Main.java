import models.*;
import models.enums.*;
import models.locker.*;
import repository.*;
import service.LockerAccessService;
import service.LockerBookingService;
import strategy.locking.*;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        // 1. Initialize Repositories and Services
        LockerRepository lockerRepository = new LockerRepository();
        BookingRepository bookingRepository = new BookingRepository();
        LockProvider lockProvider = new InMemoryLockProvider();
        LockerAccessService accessService = new LockerAccessService(lockerRepository);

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

        // Scenario 4: Physical Access Control (Using Medium Locker M1)
        System.out.println("\n--- Scenario 4: Physical Access Control ---");
        try {
            // 1. Setup: User Alpha books M1 (Medium)
            Map<LockerType, Integer> req4 = new HashMap<>();
            req4.put(LockerType.MEDIUM, 1);

            Booking b4 = bookingService.createBooking("User_Alpha", req4);
            bookingService.confirmBooking(b4.getBookingId(), PaymentType.UPI);

            // This will grab M1 because it's the only Medium seeded in your data
            String assignedLockerId = b4.getLockerIds().get(0);
            System.out.println("User_Alpha successfully booked: " + assignedLockerId);

            // 2. Authorized Unlock
            System.out.println("Attempting authorized unlock...");
            accessService.unlock("User_Alpha", assignedLockerId);
            // Add logic check: isLocked should now be false

            // 3. Unauthorized Attempt
            System.out.print("User_Beta attempting to open Alpha's locker: ");
            accessService.unlock("User_Beta", assignedLockerId);

        } catch (SecurityException e) {
            System.out.println("Blocked as expected: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

    }
}