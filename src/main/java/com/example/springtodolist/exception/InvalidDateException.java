package com.example.springtodolist.exception;

public class InvalidDateException extends BusinessException {
    public InvalidDateException(String date) {
        super(ErrorCode.INVALID_DATE, "Invalid date format: " + date);
    }
}
