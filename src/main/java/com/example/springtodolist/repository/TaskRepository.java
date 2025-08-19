package com.example.springtodolist.repository;

import com.example.springtodolist.model.Status;
import com.example.springtodolist.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {

    List<Task> findAllByStatus(Status status);

    List<Task> findAllByOrderByCompletionDateDesc();
}
