package com.care.service;

import com.care.dto.*;
import com.care.entity.Order;
import com.care.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mariadb.MariaDBContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
public class CareServiceTest {

    @Container
    @ServiceConnection
    static MariaDBContainer mariaDB =
            new MariaDBContainer("mariadb:11.4")
                    .withUsername("root")
                    .withPassword("root");

    @Container
    static RabbitMQContainer rabbitMQ =
            new RabbitMQContainer("rabbitmq:3.13-management");

    @DynamicPropertySource
    static void configureRabbitMQ(
            DynamicPropertyRegistry registry) {

        registry.add("spring.rabbitmq.host",
                rabbitMQ::getHost);

        registry.add("spring.rabbitmq.port",
                rabbitMQ::getAmqpPort);

        registry.add("spring.rabbitmq.username",
                rabbitMQ::getAdminUsername);

        registry.add("spring.rabbitmq.password",
                rabbitMQ::getAdminPassword);
    }

    @Autowired
    private CareService service;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void createOrder() {
        OrderDto dto = createDto();

        dto = service.create(dto);

        assertTrue(orderRepository.findById(dto.getOrderId()).isPresent());
    }

    private OrderDto createDto() {
        OrderDto dto = new OrderDto();

        ProductDto productDto = new ProductDto();
        productDto.setProductName(ProductNameEnum.Internet);
        productDto.setPackageName(PackageNameEnum.Internet_1Gbps);

        ClientDto clientDto = new ClientDto();
        clientDto.setInstallationDate(LocalDateTime.now());
        clientDto.setInstallationAddress("address 1");
        clientDto.setPhoneNumber("123");
        clientDto.setFirstName("John");
        clientDto.setLastName("Smith");
        clientDto.setEmail("test@test.com");
        clientDto.setClientId(UUID.randomUUID());

        dto.setOrderId(UUID.randomUUID());
        dto.setCreatedOn(LocalDateTime.now());
        dto.setProducts(new ArrayList<>());
        dto.setClient(clientDto);
        dto.getProducts().add(productDto);

        return dto;
    }
}
