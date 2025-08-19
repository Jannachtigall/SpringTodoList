package com.example.springtodolist.exception;

public class InvalidStatusException extends BusinessException {
    public InvalidStatusException(String status) {
        super(ErrorCode.INVALID_STATUS, "Invalid status: " + status);
    }
}
