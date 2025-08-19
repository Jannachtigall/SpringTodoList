package com.example.springtodolist.dto;

import com.example.springtodolist.model.Status;

import java.time.LocalDate;

public record TaskResponse (
        Integer id,
        String name,
        String description,
        LocalDate completionDate,
        Status status
) {
}
