package com.example.springtodolist.mapper;

import com.example.springtodolist.dto.TaskRequest;
import com.example.springtodolist.dto.TaskResponse;
import com.example.springtodolist.model.Status;
import com.example.springtodolist.model.Task;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class TaskMapper {

    public Task fromTaskRequestToTask(TaskRequest request) {
        return Task.builder()
                .name(request.name())
                .description(request.description())
                .completionDate(LocalDate.parse(request.completionDate()))
                .status(Status.valueOf(request.status()))
                .build();
    }

    public TaskResponse fromTaskToTaskResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getName(),
                task.getDescription(),
                task.getCompletionDate(),
                task.getStatus()
        );
    }
}
