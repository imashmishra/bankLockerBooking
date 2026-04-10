package strategy.payment;

import models.enums.PaymentType;

public class CardPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean pay(PaymentType paymentType){
        return true;
    }
}
