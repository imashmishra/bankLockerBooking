package service;

import models.locker.Locker;
import repository.LockerRepository;

public class LockerAccessService {
    private final LockerRepository lockerRepository;

    public LockerAccessService(LockerRepository repository) {
        this.lockerRepository = repository;
    }

    public void unlock(String userId, String lockerId) {
        Locker locker = lockerRepository.getLockerById(lockerId);

        // SRP: Only cares about "Can this user open this door?"
        if (locker != null && userId.equals(locker.getOwnerId())) {
            locker.setLocked(false);
            System.out.println("Hardware Command Sent: Unlocking door " + lockerId);
        } else {
            throw new SecurityException("Access Denied.");
        }
    }

    public void lock(String userId, String lockerId) {
        Locker locker = lockerRepository.getLockerById(lockerId);
        if (locker != null && userId.equals(locker.getOwnerId())) {
            locker.setLocked(true);
            System.out.println("Hardware Command Sent: Securing door " + lockerId);
        }
    }
}
