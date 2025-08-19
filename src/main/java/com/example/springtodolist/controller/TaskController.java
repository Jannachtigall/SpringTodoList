package com.example.springtodolist.controller;

import com.example.springtodolist.dto.TaskRequest;
import com.example.springtodolist.dto.TaskResponse;
import com.example.springtodolist.model.Task;
import com.example.springtodolist.service.TaskService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<List<TaskResponse>> findAll() {
        return ResponseEntity.ok(taskService.findAll());
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.createTask(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Integer id, @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Integer id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/filtered/{status}")
    public ResponseEntity<List<TaskResponse>> filteredByStatus(@PathVariable String status) {
        return ResponseEntity.ok(taskService.filteredByStatus(status));
    }

    @GetMapping("/sorted/{param}")
    public ResponseEntity<List<TaskResponse>> sortedByParam(@PathVariable String param) {
        return ResponseEntity.ok(taskService.sortedByParam(param));
    }
}
