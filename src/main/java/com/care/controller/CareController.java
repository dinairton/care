package com.care.controller;


import com.care.dto.OrderDto;
import com.care.service.CareService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value="/api/care")
@RequiredArgsConstructor
public class CareController {

    private static final Logger logger = LoggerFactory.getLogger(CareController.class);

    private final CareService careService;

    @PostMapping(value="/process")
    public ResponseEntity<OrderDto> create(@Valid @RequestBody OrderDto dto) {
        logger.info("Processing order taking....");
        return ResponseEntity.ok(careService.process(dto));
    }

}
