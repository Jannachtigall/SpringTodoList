package com.example.springtodolist.service;

import com.example.springtodolist.dto.TaskRequest;
import com.example.springtodolist.dto.TaskResponse;
import com.example.springtodolist.exception.*;
import com.example.springtodolist.mapper.TaskMapper;
import com.example.springtodolist.model.Status;
import com.example.springtodolist.model.Task;
import com.example.springtodolist.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;

    private final Task task = Task.builder()
            .id(1)
            .name("Test Task")
            .description("Test Description")
            .completionDate(LocalDate.of(2024, 1, 15))
            .status(Status.TODO)
            .build();

    private final TaskResponse taskResponse = new TaskResponse(
            1, "Test Task", "Test Description",
            LocalDate.parse("2024-01-15"), Status.TODO
    );

    private final TaskRequest taskRequest = new TaskRequest(
            "Test Task", "Test Description", "2024-01-15", "TODO"
    );

    @Test
    void findAll_ShouldReturnListOfTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(task));
        when(taskMapper.fromTaskToTaskResponse(task)).thenReturn(taskResponse);

        List<TaskResponse> result = taskService.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(taskResponse, result.get(0));

        verify(taskRepository).findAll();
        verify(taskMapper).fromTaskToTaskResponse(task);
    }

    @Test
    void findAll_WhenNoTasks_ShouldReturnEmptyList() {
        when(taskRepository.findAll()).thenReturn(List.of());

        List<TaskResponse> result = taskService.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(taskRepository).findAll();
        verifyNoInteractions(taskMapper);
    }

    @Test
    void createTask_WithValidRequest_ShouldReturnTaskResponse() {
        Task validTask = Task.builder()
                .name("Test Task")
                .description("Test Description")
                .completionDate(LocalDate.of(2024, 1, 15))
                .status(Status.TODO)
                .build();

        when(taskMapper.fromTaskRequestToTask(taskRequest)).thenReturn(validTask);
        when(taskRepository.save(validTask)).thenReturn(task);
        when(taskMapper.fromTaskToTaskResponse(task)).thenReturn(taskResponse);

        TaskResponse result = taskService.createTask(taskRequest);

        assertNotNull(result);
        assertEquals(taskResponse, result);

        verify(taskMapper).fromTaskRequestToTask(taskRequest);
        verify(taskRepository).save(validTask);
        verify(taskMapper).fromTaskToTaskResponse(task);
    }

    @Test
    void createTask_WithInvalidStatusInRequest_ShouldThrowInvalidStatusException() {
        TaskRequest invalidStatusRequest = new TaskRequest(
                "Test", "Desc", "2024-01-15", "INVALID_STATUS"
        );

        when(taskMapper.fromTaskRequestToTask(invalidStatusRequest))
                .thenThrow(new IllegalArgumentException("Invalid status"));

        assertThrows(InvalidStatusException.class, () ->
                taskService.createTask(invalidStatusRequest)
        );

        verify(taskMapper).fromTaskRequestToTask(invalidStatusRequest);
        verifyNoInteractions(taskRepository);
    }

    @Test
    void createTask_WhenRepositoryThrowsException_ShouldPropagateException() {
        Task validTask = Task.builder()
                .name("Test Task")
                .description("Test Description")
                .completionDate(LocalDate.of(2024, 1, 15))
                .status(Status.TODO)
                .build();

        when(taskMapper.fromTaskRequestToTask(taskRequest)).thenReturn(validTask);
        when(taskRepository.save(validTask)).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () ->
                taskService.createTask(taskRequest)
        );

        verify(taskMapper).fromTaskRequestToTask(taskRequest);
        verify(taskRepository).save(validTask);
        verify(taskMapper, never()).fromTaskToTaskResponse(any());
    }

    @Test
    void updateTask_WithExistingId_ShouldUpdateAndReturnTask() {
        TaskRequest updateRequest = new TaskRequest(
                "Updated Task", "Updated Description", "2024-02-20", "IN_PROGRESS"
        );

        Task updatedTask = Task.builder()
                .id(1)
                .name("Updated Task")
                .description("Updated Description")
                .completionDate(LocalDate.of(2024, 2, 20))
                .status(Status.IN_PROGRESS)
                .build();

        TaskResponse updatedResponse = new TaskResponse(
                1, "Updated Task", "Updated Description", LocalDate.parse("2024-02-20"), Status.IN_PROGRESS
        );

        when(taskRepository.findById(1)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);
        when(taskMapper.fromTaskToTaskResponse(updatedTask)).thenReturn(updatedResponse);

        TaskResponse result = taskService.updateTask(1, updateRequest);

        assertNotNull(result);
        assertEquals("Updated Task", result.name());
        assertEquals(Status.IN_PROGRESS, result.status());

        verify(taskRepository).findById(1);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTask_WithNonExistingId_ShouldThrowTaskNotFoundException() {
        when(taskRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () ->
                taskService.updateTask(999, taskRequest)
        );

        verify(taskRepository).findById(999);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void updateTask_WithInvalidDate_ShouldThrowInvalidDateException() {
        TaskRequest invalidRequest = new TaskRequest(
                "Test", "Desc", "invalid-date", "TODO"
        );

        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        assertThrows(InvalidDateException.class, () ->
                taskService.updateTask(1, invalidRequest)
        );
    }

    @Test
    void updateTask_WithInvalidStatus_ShouldThrowInvalidStatusException() {
        TaskRequest invalidRequest = new TaskRequest(
                "Test", "Desc", "2024-01-15", "INVALID_STATUS"
        );

        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        assertThrows(InvalidStatusException.class, () ->
                taskService.updateTask(1, invalidRequest)
        );
    }

    @Test
    void deleteTask_WithExistingId_ShouldDeleteTask() {
        when(taskRepository.existsById(1)).thenReturn(true);

        taskService.deleteTask(1);

        verify(taskRepository).existsById(1);
        verify(taskRepository).deleteById(1);
    }

    @Test
    void deleteTask_WithNonExistingId_ShouldThrowTaskNotFoundException() {
        when(taskRepository.existsById(999)).thenReturn(false);

        assertThrows(TaskNotFoundException.class, () ->
                taskService.deleteTask(999)
        );

        verify(taskRepository).existsById(999);
        verify(taskRepository, never()).deleteById(any());
    }

    @Test
    void filteredByStatus_WithValidStatus_ShouldReturnFilteredTasks() {
        when(taskRepository.findAllByStatus(Status.TODO)).thenReturn(List.of(task));
        when(taskMapper.fromTaskToTaskResponse(task)).thenReturn(taskResponse);

        List<TaskResponse> result = taskService.filteredByStatus("TODO");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(taskResponse, result.get(0));

        verify(taskRepository).findAllByStatus(Status.TODO);
    }

    @Test
    void filteredByStatus_WithInvalidStatus_ShouldThrowInvalidStatusException() {
        assertThrows(InvalidStatusException.class, () ->
                taskService.filteredByStatus("INVALID_STATUS")
        );

        verifyNoInteractions(taskRepository);
    }

    @Test
    void filteredByStatus_WithCaseInsensitiveStatus_ShouldWork() {
        when(taskRepository.findAllByStatus(Status.TODO)).thenReturn(List.of(task));
        when(taskMapper.fromTaskToTaskResponse(task)).thenReturn(taskResponse);

        List<TaskResponse> result = taskService.filteredByStatus("todo");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void sortedByParam_WithDateParam_ShouldReturnDateSortedTasks() {
        when(taskRepository.findAllByOrderByCompletionDateDesc()).thenReturn(List.of(task));
        when(taskMapper.fromTaskToTaskResponse(task)).thenReturn(taskResponse);

        List<TaskResponse> result = taskService.sortedByParam("date");

        assertNotNull(result);
        assertEquals(1, result.size());

        verify(taskRepository).findAllByOrderByCompletionDateDesc();
    }

    @Test
    void sortedByParam_WithStatusParam_ShouldReturnStatusSortedTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(task));
        when(taskMapper.fromTaskToTaskResponse(task)).thenReturn(taskResponse);

        List<TaskResponse> result = taskService.sortedByParam("status");

        assertNotNull(result);
        assertEquals(1, result.size());

        verify(taskRepository).findAll();
    }

    @Test
    void sortedByParam_WithInvalidParam_ShouldThrowBusinessException() {
        BusinessException exception = assertThrows(BusinessException.class, () ->
                taskService.sortedByParam("invalid")
        );

        assertEquals(ErrorCode.INVALID_SORT_PARAM, exception.getErrorCode());
    }

}