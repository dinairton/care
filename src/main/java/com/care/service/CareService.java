package com.care.service;

import com.care.dto.ClientDto;
import com.care.dto.OrderDto;
import com.care.dto.ProductDto;
import com.care.dto.StatusEnum;
import com.care.entity.Client;
import com.care.entity.Order;
import com.care.entity.Product;
import com.care.repository.ClientRepository;
import com.care.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CareService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;

    public OrderDto process(OrderDto orderDto) {

        ClientDto clientDto = orderDto.getClient();
        Client client = new Client();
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
        order.setStatus(StatusEnum.Pending);

        for(ProductDto productDto: orderDto.getProducts()) {
            Product product = new Product();
            product.setOrder(order);
            product.setProductName(productDto.getProductName());
            product.setPackageName(productDto.getPackageName());
            order.getProducts().add(product);
        }

        orderRepository.save(order);

        return orderDto;
    }
}
