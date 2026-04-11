package repository;

import lombok.Getter;
import models.enums.LockerType;
import models.locker.Locker;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
public class LockerRepository {
    private final Map<String, Locker> smallLocker = new HashMap<>();
    private final Map<String, Locker> mediumLocker = new HashMap<>();
    private final Map<String, Locker> largeLocker = new HashMap<>();

    public void save(Locker locker){
        if (locker.getLockerType().equals(LockerType.SMALL)){
            smallLocker.put(locker.getId(), locker);
        } else if (locker.getLockerType().equals(LockerType.MEDIUM)) {
            mediumLocker.put(locker.getId(), locker);
        } else {
            largeLocker.put(locker.getId(), locker);
        }
    }

    public Locker getSmallLocker(String lockerId){
        return smallLocker.get(lockerId);
    }

    public Locker getMediumLocker(String lockerId){
        return mediumLocker.get(lockerId);
    }

    public Locker getLargeLocker(String lockerId){
        return largeLocker.get(lockerId);
    }

    public List<Locker> findAvailable(LockerType type, int count) {
        Map<String, Locker> targetMap;
        if (type == LockerType.SMALL) targetMap = smallLocker;
        else if (type == LockerType.MEDIUM) targetMap = mediumLocker;
        else targetMap = largeLocker;

        return targetMap.values().stream()
                .filter(l -> !l.isLocked())
                .limit(count)
                .collect(Collectors.toList());
    }

    public Locker getLockerById(String id) {
        if (smallLocker.containsKey(id)) return smallLocker.get(id);
        if (mediumLocker.containsKey(id)) return mediumLocker.get(id);
        if (largeLocker.containsKey(id)) return largeLocker.get(id);

        return null; // Or throw a LockerNotFoundException
    }

}
