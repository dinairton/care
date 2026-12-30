package com.care.service;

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
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class CareService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;
    private final RestClient restClient;

    @Value("${app.productsNotApproved}")
    private String productsNotApproved;

    public OrderDto process(OrderDto orderDto) {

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
                                      .anyMatch(prd ->prd.getStatus().equals(StatusProductEnum.Pending));

        if (!productPending)
           sendOrderToOrderingFulfilment(orderDto);

        return orderDto;
    }

    public void sendOrderToOrderingFulfilment(OrderDto dto) {

        log.info("Sending order to ordering fulfilment......");

        restClient.post()
                .uri("/api/ordering/create")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .body(OrderDto.class);

    }
}
