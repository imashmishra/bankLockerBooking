package models.locker;

import models.enums.LockerType;

public class MediumLocker extends Locker {
    private static final double BASE_PRICE = 150.0;
    private static final double PER_DAY_PRICE = 80.0;
    private static final double AS_PER_SIZE_PRICE = 100.0;

    public MediumLocker(String id) {
        super(id, LockerType.MEDIUM);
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
