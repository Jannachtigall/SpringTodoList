package com.example.springtodolist.service;

import com.example.springtodolist.dto.TaskRequest;
import com.example.springtodolist.dto.TaskResponse;
import com.example.springtodolist.exception.*;
import com.example.springtodolist.mapper.TaskMapper;
import com.example.springtodolist.model.Status;
import com.example.springtodolist.model.Task;
import com.example.springtodolist.repository.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public List<TaskResponse> findAll() {
        return taskRepository.findAll()
                .stream()
                .map(taskMapper::fromTaskToTaskResponse)
                .toList();
    }

    public TaskResponse createTask(TaskRequest request) {
        Task task;
        try {
            task = taskRepository.save(taskMapper.fromTaskRequestToTask(request));
        } catch (DateTimeParseException e) {
            throw new InvalidDateException(request.completionDate());
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusException(request.status());
        }
        return taskMapper.fromTaskToTaskResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(Integer id, TaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        try {
            task.setName(request.name());
            task.setDescription(request.description());
            task.setCompletionDate(parseDate(request.completionDate()));
            task.setStatus(parseStatus(request.status()));
        } catch (DateTimeParseException e) {
            throw new InvalidDateException(request.completionDate());
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusException(request.status());
        }

        return taskMapper.fromTaskToTaskResponse(taskRepository.save(task));
    }

    public void deleteTask(Integer id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    public List<TaskResponse> filteredByStatus(String status) {
        Status enumStatus;
        try {
            enumStatus = Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusException(status);
        }

        return taskRepository.findAllByStatus(enumStatus)
                .stream()
                .map(taskMapper::fromTaskToTaskResponse)
                .toList();
    }

    public List<TaskResponse> sortedByParam(String param) {
        switch (param) {
            case "date" -> {
                return taskRepository.findAllByOrderByCompletionDateDesc()
                        .stream()
                        .map(taskMapper::fromTaskToTaskResponse)
                        .toList();
            }
            case "status" -> {
                return taskRepository.findAll()
                        .stream()
                        .sorted(Comparator.comparingInt(t -> t.getStatus().getPriority()))
                        .map(taskMapper::fromTaskToTaskResponse)
                        .toList();
            }
            default -> throw new BusinessException(
                    ErrorCode.INVALID_SORT_PARAM,
                    "Invalid sort parameter. Use 'date' or 'status'"
            );
        }
    }

    private LocalDate parseDate(String dateString) {
        try {
            return LocalDate.parse(dateString);
        } catch (DateTimeParseException e) {
            throw new InvalidDateException(dateString);
        }
    }

    private Status parseStatus(String statusString) {
        try {
            return Status.valueOf(statusString.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusException(statusString);
        }
    }
}
