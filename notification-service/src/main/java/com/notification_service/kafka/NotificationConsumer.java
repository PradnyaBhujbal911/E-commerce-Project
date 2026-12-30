package com.notification_service.kafka;

import com.notification_service.dto.OrderEvent;

import com.notification_service.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    private EmailService emailService;

    public NotificationConsumer(EmailService emailService) {
        this.emailService = emailService;
    }


    @KafkaListener(
            topics = "order-events",
            groupId = "notification-group"
    )
    public void consume(OrderEvent event) {

        System.out.println("Event Received : " + event.getEmail());
        if (event.getStatus().equals("success")){
            emailService.sendEmail(event.getEmail(), "Transaction Completed",
                    "Your Order is Placed Successfully : " + event.getOrderId());
        }else {
            emailService.sendEmail(event.getEmail(), "Transaction InCompleted",
                    "Your Order is not Placed Successfully : " + event.getOrderId());
        }

        String subject = "Order Status Update";

        String body =
                "Order ID : " + event.getOrderId() +
                        "\nStatus : " + event.getStatus();
    }
}
