package models.locker;

import lombok.Getter;
import models.enums.LockerType;

@Getter
public class LargeLocker extends Locker {
    private static final double BASE_PRICE = 250.0;
    private static final double PER_DAY_PRICE = 100.0;
    private static final double AS_PER_SIZE_PRICE = 150.0;

    public LargeLocker(String id) {
        super(id, LockerType.LARGE);
    }

    @Override
    public double getBasePrice() {
        return BASE_PRICE;
    }

    @Override
    public double getAsPerSizePrice() {
        return AS_PER_SIZE_PRICE;
    }

    @Override
    public double getPerDayPrice() {
        return PER_DAY_PRICE;
    }
}
