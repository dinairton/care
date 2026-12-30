package com.care.controller;


import com.care.dto.OrderDto;
import com.care.service.CareService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(value="/api/care")
@RequiredArgsConstructor
@Slf4j
public class CareController {

    private final CareService careService;

    @PostMapping(value="/approved/{orderId}")
    public ResponseEntity<String> approved(@PathVariable UUID orderId) {
        log.info("Processing order taking....");
        careService.approved(orderId);
        return ResponseEntity.ok("Order sent to ordering fulfilment");
    }

}
