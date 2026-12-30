package com.care.service;

import com.care.IntegrationTestConfig;
import com.care.dto.OrderDto;
import com.care.dto.PackageNameEnum;
import com.care.dto.ProductNameEnum;
import com.care.dto.StatusProductEnum;
import com.care.entity.Order;
import com.care.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.care.Util.createDto;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Transactional
public class CareServiceTest extends IntegrationTestConfig {

    @Autowired
    private CareService service;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void createOrder() {
        OrderDto dto = createDto(ProductNameEnum.Internet, PackageNameEnum.Internet_1Gbps);

        dto = service.create(dto);

        assertTrue(orderRepository.findById(dto.getOrderId()).isPresent());
    }

    @Test
    void approveOrder() {
        OrderDto dto = createDto(ProductNameEnum.Mobile, PackageNameEnum.Mobile_Postpaid);

        dto = service.create(dto);

        Optional<Order> orderOpt = orderRepository.findById(dto.getOrderId());

        boolean productPending = orderOpt.get().getProducts().stream()
                .anyMatch(prd -> prd.getStatus().equals(StatusProductEnum.Pending));

        assertTrue(productPending);

        service.approveOrder(dto.getOrderId());

        orderOpt = orderRepository.findById(dto.getOrderId());

        productPending = orderOpt.get().getProducts().stream()
                .anyMatch(prd -> prd.getStatus().equals(StatusProductEnum.Pending));

        assertFalse(productPending);
    }


}
