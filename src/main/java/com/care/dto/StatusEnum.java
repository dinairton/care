package com.care.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Status order")
public enum StatusEnum {

    Pending,
    Processed

}
