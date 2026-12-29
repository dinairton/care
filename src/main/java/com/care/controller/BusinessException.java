package com.care.controller;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
