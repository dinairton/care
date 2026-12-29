package com.care.messaging;

import com.care.config.RabbitMqConfig;
import com.care.dto.OrderDto;
import com.care.service.CareService;
import com.care.service.EmailService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderTakingConsumer {

    private final CareService service;
    private final EmailService emailService;


    @RabbitListener(queues = RabbitMqConfig.QUEUE)
    public void receiveOrder(OrderDto orderDto) {

        System.out.println("Order received!");

        System.out.println("Order ID: " + orderDto.getOrderId());
        System.out.println("Client  : " + orderDto.getClient().getFirstName());

        orderDto = service.process(orderDto);

        try {
            emailService.sendOrderConfirmation(orderDto);
        } catch (MessagingException e) {
            log.error("An Error Occurred While Sending the Email: {0}", e.getMessage());
        }
    }
}
