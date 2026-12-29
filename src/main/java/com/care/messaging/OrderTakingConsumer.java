package com.care.messaging;

import com.care.config.RabbitMqConfig;
import com.care.dto.OrderDto;
import com.care.service.CareService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderTakingConsumer {

    private final CareService service;

    @RabbitListener(queues = RabbitMqConfig.QUEUE)
    public void receiveOrder(OrderDto order) {

        System.out.println("Order received!");

        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Client  : " + order.getClient().getFirstName());

        // Business logic here
        service.process(order);
    }
}
