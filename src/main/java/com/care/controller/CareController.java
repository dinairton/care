package com.care.controller;

import com.care.dto.OrderDto;
import com.care.service.CareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(value="/api/care")
@RequiredArgsConstructor
@Slf4j
public class CareController {

    private final CareService careService;

    @PostMapping(value="/approve/{orderId}")
    public ResponseEntity<String> approve(@PathVariable UUID orderId) {
        log.info("Processing order taking....");
        careService.approveOrder(orderId);
        return ResponseEntity.ok("Order sent to ordering fulfilment");
    }


    @GetMapping(value="/orders")
    public ResponseEntity<Page<OrderDto>> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<OrderDto> orders = careService.findAll(pageable);

        return ResponseEntity.ok(orders);
    }
}
