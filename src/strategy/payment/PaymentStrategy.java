package strategy.payment;

import models.enums.PaymentType;

public interface PaymentStrategy {
    boolean pay(PaymentType paymentType);
}
