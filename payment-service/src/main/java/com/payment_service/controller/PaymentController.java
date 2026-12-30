package com.payment_service.controller;

import com.payment_service.feign.OrderClient;
import com.payment_service.dto.OrderDto;
import com.payment_service.dto.OrderEvent;
import com.payment_service.kafka.NotificationProducer;
import com.payment_service.service.PaymentService;
import com.stripe.model.checkout.Session;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {

    private final PaymentService paymentService;

    private final NotificationProducer notificationProducer;

    private final OrderClient orderClient;

    public PaymentController(PaymentService paymentService, NotificationProducer notificationProducer, OrderClient orderClient) {
        this.paymentService = paymentService;
        this.notificationProducer = notificationProducer;
        this.orderClient = orderClient;
    }

    @PostMapping("/checkout/{orderId}")
    public String createPaymentSession(@PathVariable Long orderId) {

        Session session = paymentService.createCheckoutSession(orderId, 10000L);

        return session.getUrl();
    }
//(another one)
//    @PostMapping("/checkout/{orderId}")
//    public ResponseEntity<?> createPaymentSession(@PathVariable Long orderId) {
//
//        Session paymentUrl = paymentService.createCheckoutSession(orderId, 10000L);
//
//        return ResponseEntity.ok(Map.of(
//                "message", "Stripe session created",
//                "paymentUrl", paymentUrl.getUrl()
//        ));
//    }

    @GetMapping("/success")
    public String paymentSuccess(@RequestParam Long orderId){

        System.out.println("Complete-->" + orderId);
        //update order status
        boolean status = paymentService.markOrderAsPaid(orderId);

        if (!status) {
            return "Payment already processed for orderId " + orderId;
        }

        OrderDto order = orderClient.getOrderById(orderId);

        OrderEvent event = new OrderEvent();
        event.setOrderId(orderId);
        event.setName(order.getName());
        event.setEmail(order.getEmail());
        event.setMobile(order.getMobileNo());
        event.setStatus("success");

        notificationProducer.sendOrderEvent(event);

        return "Payment successful for orderId " + orderId;
    }

    //add one method for failure
    @GetMapping("/failure")
    public String paymentFailure(@RequestParam Long orderId) {

        System.out.println("Payment Failed for OrderId --> " + orderId);

        return "Payment failed for orderId " + orderId;
    }
}

