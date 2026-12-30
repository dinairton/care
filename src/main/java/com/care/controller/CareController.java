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

@RestController
@RequestMapping(value="/api/care")
@RequiredArgsConstructor
@Slf4j
public class CareController {

    private final CareService careService;

    @PostMapping(value="/create")
    public ResponseEntity<OrderDto> create(@Valid @RequestBody OrderDto dto) {
        log.info("Processing order taking....");
        return ResponseEntity.ok(careService.process(dto));
    }

}
