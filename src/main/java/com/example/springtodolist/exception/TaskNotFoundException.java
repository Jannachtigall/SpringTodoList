package com.example.springtodolist.exception;

public class TaskNotFoundException extends BusinessException {
    public TaskNotFoundException(Integer id) {
        super(ErrorCode.TASK_NOT_FOUND, "Task with id " + id + " not found");
    }
}