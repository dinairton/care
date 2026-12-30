package com.care.messaging;

import com.care.IntegrationTestConfig;
import com.care.dto.OrderDto;
import com.care.dto.PackageNameEnum;
import com.care.dto.ProductNameEnum;
import com.care.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static com.care.Util.createDto;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Transactional
public class OrderTakingConsumerTest extends IntegrationTestConfig {

    @Autowired
    private OrderTakingConsumer consumer;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void consumerMessaging() {
        OrderDto dto = createDto(ProductNameEnum.Internet, PackageNameEnum.Internet_1Gbps);

        consumer.receiveOrder(dto);

        assertTrue(orderRepository.findById(dto.getOrderId()).isPresent());
    }

}
