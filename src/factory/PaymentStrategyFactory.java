package factory;

import models.enums.PaymentType;
import strategy.payment.CardPaymentStrategy;
import strategy.payment.PaymentStrategy;
import strategy.payment.UPIPaymentStrategy;

public class PaymentStrategyFactory {

    public static PaymentStrategy getStrategy(PaymentType paymentType) {
        if (paymentType == null) {
            throw new IllegalArgumentException("Payment type cannot be null");
        }
        return switch (paymentType) {
            case UPI -> new UPIPaymentStrategy();
            case CARD -> new CardPaymentStrategy();
            default -> throw new IllegalArgumentException("Unknown payment type: " + paymentType);
        };
    }
}
