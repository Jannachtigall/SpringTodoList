package com.example.springtodolist.dto;

public record TaskRequest(
        String name,
        String description,
        String completionDate,
        String status
) {
}
