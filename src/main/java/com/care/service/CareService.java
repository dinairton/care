package com.care.service;

import com.care.controller.BusinessException;
import com.care.dto.ClientDto;
import com.care.dto.OrderDto;
import com.care.dto.ProductDto;
import com.care.dto.StatusProductEnum;
import com.care.entity.Client;
import com.care.entity.Order;
import com.care.entity.Product;
import com.care.repository.ClientRepository;
import com.care.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CareService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;
    private final RestClient restClient;
    private final Environment environment;

    @Value("${app.productsNotApproved}")
    private String productsNotApproved;

    @Transactional
    public OrderDto create(OrderDto orderDto) {

        ClientDto clientDto = orderDto.getClient();
        Client client = new Client();
        client.setId(clientDto.getClientId());
        client.setFirstName(clientDto.getFirstName());
        client.setLastName(clientDto.getLastName());
        client.setEmail(clientDto.getEmail());
        client.setPhoneNumber(clientDto.getPhoneNumber());
        client.setInstallationAddress(clientDto.getInstallationAddress());
        client.setInstallationDate(clientDto.getInstallationDate());

        Order order = new Order();
        order.setClient(clientRepository.save(client));
        order.setId(orderDto.getOrderId());
        order.setProducts(new ArrayList<>());
        order.setCreatedOn(orderDto.getCreatedOn());

        for(ProductDto productDto: orderDto.getProducts()) {
            Product product = new Product();
            product.setOrder(order);
            product.setProductName(productDto.getProductName());
            product.setPackageName(productDto.getPackageName());

            if (productsNotApproved.contains(productDto.getProductName().name())) {
                product.setStatus(StatusProductEnum.Pending);
            }
            else {
                product.setStatus(StatusProductEnum.Approved);
            }

            productDto.setStatus(product.getStatus());

            order.getProducts().add(product);
        }

        orderRepository.save(order);

        boolean productPending = orderDto.getProducts().stream()
                                      .anyMatch(prd -> prd.getStatus().equals(StatusProductEnum.Pending));

        if (!productPending)
           sendOrderToOrderingFulfilment(orderDto);

        return orderDto;
    }

    @Transactional
    public void approveOrder(UUID orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);

        if (orderOpt.isPresent() ) {

            for(Product prod : orderOpt.get().getProducts()) {
                prod.setStatus(StatusProductEnum.Approved);
            }

            orderRepository.save(orderOpt.get());

            sendOrderToOrderingFulfilment(toDto(orderOpt.get()));
        } else {
            throw new BusinessException("Order not found....");
        }
    }

    private OrderDto toDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setOrderId(order.getId());
        dto.setCreatedOn(order.getCreatedOn());

        Client client = order.getClient();
        ClientDto clientDto = new ClientDto();
        clientDto.setClientId(client.getId());
        clientDto.setEmail(client.getEmail());
        clientDto.setFirstName(client.getFirstName());
        clientDto.setLastName(client.getLastName());
        clientDto.setPhoneNumber(client.getPhoneNumber());
        clientDto.setInstallationAddress(client.getInstallationAddress());
        clientDto.setInstallationDate(client.getInstallationDate());

        dto.setClient(clientDto);

        dto.setProducts(new ArrayList<>());

        for(Product prod : order.getProducts()) {
            ProductDto pDto = new ProductDto();
            pDto.setStatus(prod.getStatus());
            pDto.setPackageName(prod.getPackageName());
            pDto.setProductName(prod.getProductName());
            dto.getProducts().add(pDto);
        }

        orderRepository.save(order);

        return dto;
    }

    private void sendOrderToOrderingFulfilment(OrderDto dto) {

        log.info("Sending order to ordering fulfilment......");

         if (!Arrays.stream(environment.getActiveProfiles()).toList().contains("test")) {
            restClient.post()
                    .uri("/api/ordering/create")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(OrderDto.class);
         }

    }

    public Page<OrderDto> findAll(Pageable pageable) {
        Page<Order> page = orderRepository.findAll(pageable);
        return page.map(this::toDto);
    }
}
