package strategy.payment;

import models.enums.PaymentType;

public class UPIPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean pay(PaymentType paymentType){
        return true;
    }
}
