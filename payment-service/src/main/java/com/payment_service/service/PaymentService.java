package com.payment_service.service;

import com.payment_service.feign.OrderClient;
import org.springframework.stereotype.Service;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

@Service
public class PaymentService {

    private OrderClient orderClient;

    public PaymentService(OrderClient orderClient) {
        this.orderClient = orderClient;
    }

    public Session createCheckoutSession(Long orderId, Long amount){

        SessionCreateParams params = SessionCreateParams.builder()
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setSuccessUrl("http://localhost:8085/api/v1/payment/success?orderId=" + orderId)
                        .setCancelUrl("http://localhost:8085/api/v1/payment/failure?orderId=" + orderId)
                        .addLineItem(
                                SessionCreateParams.LineItem.builder()
                                        .setQuantity(1L)
                                        .setPriceData(
                                                SessionCreateParams.LineItem.PriceData.builder()
                                                        .setCurrency("inr")
                                                        .setUnitAmount(amount)//in paise
                                                        .setProductData(
                                                                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                        .setName("Order Payment")
                                                                        .build()
                                                        )
                                                        .build()
                                        )
                                        .build()
                        )
                        .build();

        try {
            return Session.create(params);
        }catch (Exception e){
            throw new RuntimeException("Error creating Stripe session", e);
        }
    }

    public boolean markOrderAsPaid(Long orderId) {
        //write the code to update the order
        boolean status = orderClient.updateOrderStatus(orderId);
        return status;
    }
}

