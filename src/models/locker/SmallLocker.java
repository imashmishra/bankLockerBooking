package models.locker;

import models.enums.LockerType;

public class SmallLocker extends Locker {
    private static final double BASE_PRICE = 80.0;
    private static final double PER_DAY_PRICE = 50.0;
    private static final double AS_PER_SIZE_PRICE = 50.0;

    public SmallLocker(String id) {
        super(id, LockerType.SMALL);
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
