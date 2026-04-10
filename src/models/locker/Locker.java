package models.locker;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import models.enums.LockerType;

import java.time.Instant;

@Getter
public abstract class Locker {

    private final String id;
    private final LockerType lockerType;
    @Setter
    private Instant createAt;
    @Setter
    private boolean locked;
    @Setter
    private String ownerId;
    @Setter
    private Instant reservedAt;

    public Locker(String id, LockerType lockerType) {
        this.id = id;
        this.lockerType = lockerType;
    }

    public abstract double getBasePrice();
    public abstract double getPerDayPrice();
    public abstract double getAsPerSizePrice();
}
